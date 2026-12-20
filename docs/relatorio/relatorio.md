# Arquitetura e segurança

## Arquitetura da API

A API está feita em Spring Boot e guarda os dados numa base de dados SQLite (`cotravel.db`). O acesso à base de dados passa só por JPA, com o Hibernate e o dialeto SQLite do `hibernate-community-dialects`; não há JDBC direto em lado nenhum do projeto. O servidor arranca na porta 8081 e todas as rotas estão debaixo de `/api/v1`.

O código está dividido nestes packages:

| Package | O que tem |
|---|---|
| `controllers` | os controladores REST, um por grupo de endpoints |
| `entities` | as entidades JPA (User, Trip, TripMember, Round, Proposal, Vote, ...) e os enums de estado |
| `repositories` | as interfaces Spring Data, uma por entidade |
| `dto` | os objetos que entram e saem da API, escritos como `record` |
| `security` | a configuração do login, do JWT e das passwords |
| `exceptions` | o `ApiException` e o tratamento global de erros |
| `config` | o cabeçalho do OpenAPI gerado pelo springdoc |

Temos dez controladores, um por recurso do contrato: autenticação, perfil (`/me`), viagens, membros, convites, rondas, notas da ronda, propostas, votos e itinerário. Cada um está partido em duas partes. Uma interface, por exemplo `AuthOperations`, tem as rotas (`@PostMapping`, `@GetMapping`, ...) e as anotações do Swagger com os códigos de resposta do contrato. A classe `AuthController` implementa essa interface e só tem a lógica. Fizemos assim porque o contrato tem 34 endpoints, e com as anotações todas misturadas na lógica os controladores ficavam muito difíceis de ler. Assim também é fácil comparar o Swagger gerado com o `openapi.yaml` que está no GitLab, que o enunciado obriga a estar igual ao código.

Um pedido segue este caminho:

```
cliente → filtros do Spring Security → controlador → repositório → entidade (BD)
                                            ↓
cliente ← JSON ← DTO ←──────────────────────┘
```

Os controladores nunca devolvem entidades, devolvem sempre um DTO. O caso que nos levou a isto foi o `User`, porque a entidade tem o hash da password e, se a devolvêssemos diretamente, o hash ia parar ao JSON. Os DTOs também nos deixam ter os nomes e o formato exatos do contrato sem mexer no modelo da base de dados.

<!-- [confirmar depois do merge das fatias] Neste momento a lógica está nos controladores e o package services está vazio. Se as rondas ou o consolidar ganharem serviços, falar deles aqui. -->

### Erros

Todos os erros saem com o mesmo corpo do contrato, `{"status": 409, "message": "..."}`. Quando um controlador quer devolver um erro, lança um `ApiException` com o código HTTP e a mensagem. O `GlobalExceptionHandler` (um `@RestControllerAdvice`) apanha-o e monta a resposta. Esse handler apanha também qualquer exceção que não estivesse prevista, que dá 500 e fica registada no log. Tem ainda um caso para os erros de validação com `@Valid`, que dão 400, embora por agora as validações do registo sejam feitas à mão no controlador.

O contrato tem mais de 30 endpoints, por isso não implementámos todos nesta fase. Propusemos ao GPS 34 e ao G21, na issue #1 do GitLab, quais faziam parte do MVP. Os restantes estão declarados com a rota certa e lançam `ApiException.notImplemented()`, que devolve 501 com uma mensagem a explicar. Ficaram assim o 4 e o 5, o 9 e o 10, do 13 ao 19, o 23, o 33 e o 34.

A base de dados é criada pelo Hibernate a partir das entidades (`spring.jpa.hibernate.ddl-auto=update`).

## Segurança

Seguimos o modelo das aulas práticas. O login é feito com HTTP Basic e devolve um JWT assinado com RS256, e os restantes endpoints protegidos só aceitam pedidos que tragam esse token.

### Três cadeias de filtros

Em vez de uma configuração só, a `SecurityConfig` tem três `SecurityFilterChain`, uma para cada tipo de rota:

1. `/api/v1/auth/login` aceita só HTTP Basic (`Authorization: Basic base64(email:password)`).
2. `/api/v1/auth/register` e o Swagger (`/swagger-ui/**`, `/v3/api-docs/**`) são públicos, porque na issue #1 propusemos ao GPS que só o registo e o login dispensassem autenticação.
3. Todo o resto é um resource server OAuth2 e só passa com `Authorization: Bearer <token>`. Sem token, ou com um token inválido ou expirado, a resposta é 401.

Nenhuma das três guarda sessão no servidor, por isso cada pedido traz a sua própria credencial. Foi também por isso que desligámos a proteção contra CSRF. Esse ataque aproveita-se dos cookies que o browser envia sozinho, e aqui o token vai num cabeçalho que o cliente tem de pôr de propósito.

### Login e token

No login, o Spring lê o cabeçalho Basic e entrega o email e a password ao nosso `UserAuthenticationProvider`. Esse provider procura o utilizador pelo email (`findByEmail`) e compara a password com o hash guardado (`passwordEncoder.matches`). Se não bater certo, o pedido acaba em 401.

Se bater certo, o `TokenService` gera o JWT com estes campos:

- `sub`: o email do utilizador
- `iss`: `self`
- `iat` e `exp`: a hora em que foi emitido e a hora a que expira, uma hora depois
- `scope`: as autoridades do utilizador (por agora só `USER`)

O token é assinado com a chave privada RSA (`NimbusJwtEncoder`) e validado com a chave pública (`NimbusJwtDecoder`). O par de chaves está em `src/main/resources/certificates/` em formato PEM e é carregado pelo `RsaKeysProperties`, a partir das propriedades `rsa.private-key` e `rsa.public-key`.

Escolhemos RS256 em vez de HS256 porque só quem tem a chave privada consegue assinar tokens, e para verificar um token basta a chave pública. Com HS256 o segredo que assina é o mesmo que verifica, e teria de estar copiado em todos os sítios que validam tokens. Pensámos também na fase seguinte. Se a API passar a correr em mais do que um servidor, cada um deles só precisa da chave pública.

Nos endpoints protegidos, o Spring valida o token antes de o pedido chegar ao controlador. O controlador fica a saber quem é o utilizador através de `authentication.getName()`, que devolve o `sub`, ou seja, o email. É assim que o `GET /me` sabe que perfil devolver.

### Registo

O `POST /auth/register` é público. Primeiro confirma que o username, o email e a password vieram no pedido (senão dá 400) e que o email e o username ainda não existem (senão dá 409). Depois guarda o utilizador com a password já em hash e responde 201 com um token, para o cliente não ter de fazer login logo a seguir ao registo.

### Passwords

As passwords nunca ficam em claro na base de dados. Usamos o `DelegatingPasswordEncoder` do Spring, que por defeito usa BCrypt e guarda o algoritmo à frente do hash (`{bcrypt}$2a$10$...`). O BCrypt mete um salt aleatório em cada password, por isso duas pessoas com a mesma password ficam com hashes diferentes. Também é lento de propósito (fator de custo 10), o que torna muito mais caro adivinhar passwords por força bruta. O prefixo `{bcrypt}` deixa-nos mudar de algoritmo mais tarde sem invalidar as passwords que já existem.

### Limitações que conhecemos

- As chaves RSA estão dentro do projeto, por isso vão também dentro do JAR. Para um trabalho chega, mas num sistema a sério a chave privada ficava fora do código, numa variável de ambiente ou num ficheiro só do servidor.
- O token dura uma hora e não há refresh token, por isso a seguir a esse tempo é preciso fazer login outra vez. Também não dá para revogar um token antes de ele expirar.
- Os 401 que o próprio Spring Security devolve (pedido sem token ou com token inválido) não trazem o corpo `{"status", "message"}` do contrato, porque são gerados antes de o pedido chegar ao `GlobalExceptionHandler`.
