# CoTravel API — PD G25

Contrato da API REST do CoTravel entre o grupo de GPS G34 (front-end) e os grupos de PD G25 e G21 (back-end).

- `CoTravel_API_Contract_G25.docx` — contrato v3.0.1 (28 out 2026), no template da cadeira
- `openapi.yaml` — o mesmo contrato em OpenAPI 3

Back-end do G25: `http://localhost:8081/api/v1`

## Correr localmente

As chaves RSA que assinam os tokens JWT não estão no repositório. Gera um par antes de arrancar:

```bash
cd src/main/resources/certificates
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl rsa -in private.pem -pubout -out public.pem
```

Depois `./mvnw spring-boot:run`.

Trabalho prático de Programação Distribuída (ISEC, 2026/27), grupo G25.
