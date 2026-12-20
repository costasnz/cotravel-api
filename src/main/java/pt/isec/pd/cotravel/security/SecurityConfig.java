package pt.isec.pd.cotravel.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import pt.isec.pd.cotravel.notificacoes.DifusorEventos;
import pt.isec.pd.cotravel.notificacoes.Evento;
import pt.isec.pd.cotravel.notificacoes.TipoEvento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

// Login com Basic, registo, Swagger e WebSocket abertos, o resto com JWT RS256 (ex. 17 das aulas).
@Configuration
public class SecurityConfig {
    // o Spring passa o DifusorEventos como parâmetro, tal como faz com o HttpSecurity
    @Bean
    public SecurityFilterChain loginFilterChain(HttpSecurity http, DifusorEventos difusor) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher("/api/v1/auth/login")
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(loginEntryPoint(difusor)))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    @Bean
    public SecurityFilterChain unauthenticatedFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher("/api/v1/auth/register", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html",
                        "/ws/**")   // fase 3: o WebSocket dos eventos fica aberto (o enunciado pede assim)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    @Bean
    public SecurityFilterChain genericFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(jsonEntryPoint()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Guarda as passwords com BCrypt e marca o algoritmo à frente: "{bcrypt}$2a$10$...".
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Os 401 do Spring Security saem antes dos controllers, por isso o GlobalExceptionHandler não os apanha.
    @Bean
    public AuthenticationEntryPoint jsonEntryPoint() {
        return (request, response, ex) -> writeError(response, 401, "Missing, invalid or expired token.");
    }

    // No login o contrato separa os dois casos: sem credenciais é 400, credenciais erradas é 401.
    // Fase 3: é também aqui que se avisa o login falhado, porque com Basic errado o pedido nunca chega ao AuthController.
    private AuthenticationEntryPoint loginEntryPoint(DifusorEventos difusor) {
        return (request, response, ex) -> {
            String header = request.getHeader("Authorization");
            if (header == null) {
                difusor.publicar(Evento.falha(TipoEvento.LOGIN, null, "E-mail or password missing."));   // falha sem email nenhum: o motivo é "sem credenciais"
                writeError(response, 400, "E-mail or password missing.");
            } else {
                difusor.publicar(Evento.falha(TipoEvento.LOGIN, emailDoBasic(header), "Wrong e-mail or password."));   // falha com o email que veio no cabeçalho
                writeError(response, 401, "Wrong e-mail or password.");
            }
        };
    }

    // O cabeçalho chega assim: "Basic YW5hQG1haWwucHQ6c2VncmVkbw=="
    // O que está depois de "Basic " é "email:password" em base64. Queremos só o email.
    private static String emailDoBasic(String header) {
        if (!header.regionMatches(true, 0, "Basic ", 0, 6))
            return null;
        try {
            String base64 = header.substring(6);                    // o que vem depois de "Basic "
            byte[] bytes = Base64.getDecoder().decode(base64); // descodifica
            String par = new String(bytes, StandardCharsets.UTF_8);
            int doisPontos = par.indexOf(":");                   // o email acaba nos dois pontos
            return doisPontos >= 0 ? par.substring(0, doisPontos) : par;
        } catch (IllegalArgumentException e) {
            return null; // base64 mal formado
        }
    }

    private static void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
