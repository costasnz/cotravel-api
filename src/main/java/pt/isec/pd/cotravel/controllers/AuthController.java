package pt.isec.pd.cotravel.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.notificacoes.DifusorEventos;
import pt.isec.pd.cotravel.notificacoes.Evento;
import pt.isec.pd.cotravel.notificacoes.TipoEvento;
import pt.isec.pd.cotravel.repositories.UserRepository;
import pt.isec.pd.cotravel.security.TokenService;

import java.util.List;

@RestController
public class AuthController implements AuthOperations {
    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DifusorEventos difusor;

    private static final String USERNAME_REGEX = "^[A-Za-z0-9_]{3,30}$";                       // só letras, números e _ ; entre 3 e 30
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";    // algo@algo.algo, sem espaços

    public AuthController(TokenService tokenService, UserRepository userRepository, PasswordEncoder passwordEncoder,
                          DifusorEventos difusor) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.difusor = difusor;
    }

    // Fase 3: toda a tentativa de registo é avisada, corra bem ou mal (400, 409).
    // O registo antigo passou tal e qual para o registar() aqui em baixo; este método só embrulha e avisa.
    @Override
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest body) {
        String email = body == null ? null : body.email();
        try {
            ResponseEntity<AuthResponse> resposta = registar(body);
            difusor.publicar(Evento.sucesso(TipoEvento.REGISTO, email, null));   // correu bem: avisa
            return resposta;
        } catch (ApiException e) {
            difusor.publicar(Evento.falha(TipoEvento.REGISTO, email, e.getMessage()));   // correu mal: avisa, e o motivo é a mensagem da exceção
            throw e; // volta a lançar, para o cliente receber o 400/409 como antes
        }
    }

    private ResponseEntity<AuthResponse> registar(RegisterRequest body) {
        // 400 — regras do contrato: openapi.yaml, schema RegisterRequest (linhas 869–881)
        if (vazio(body.username()) || vazio(body.displayName()) || vazio(body.email()) || vazio(body.password()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing fields.");
        if (!body.username().matches(USERNAME_REGEX))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username must have 3-30 characters: letters, numbers or _.");
        if (!body.email().matches(EMAIL_REGEX))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid email.");
        if (body.password().length() < 8)                                                // password com menos de 8
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must have at least 8 characters.");
        if (body.generalRestrictions() != null && body.generalRestrictions().length() > 2000) // restrições: podem vir null; se vierem, no máximo 2000
            throw new ApiException(HttpStatus.BAD_REQUEST, "generalRestrictions must have at most 2000 characters.");

        if (userRepository.existsByEmail(body.email()) || userRepository.existsByUsername(body.username()))
            throw new ApiException(HttpStatus.CONFLICT, "Email or username already in use.");     // 409

        String hash = passwordEncoder.encode(body.password());
        User user = userRepository.save(new User(body.username(), body.email(), body.displayName(), hash, body.generalRestrictions()));

        // o token precisa de um Authentication: o mesmo que o UserAuthenticationProvider devolve no login
        Authentication auth = new UsernamePasswordAuthenticationToken(user.getEmail(), null, List.of(new SimpleGrantedAuthority("USER")));
        Jwt jwt = tokenService.generateToken(auth);

        UserResponse dto = new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(),
                user.getEmail(), user.getGeneralRestrictions(), user.getCreatedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(jwt.getTokenValue(), jwt.getExpiresAt(), dto)); // 201
    }

    @Override
    public ResponseEntity<AuthResponse> login(Authentication authentication) {
        Jwt jwt = tokenService.generateToken(authentication);

        // o contrato quer o utilizador na resposta (AuthResponse.user é required)
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        UserResponse dto = new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(),
                user.getEmail(), user.getGeneralRestrictions(), user.getCreatedAt());
        difusor.publicar(Evento.sucesso(TipoEvento.LOGIN, user.getEmail(), null));   // login bem-sucedido: avisa
        // O login falhado não chega aqui: é avisado no loginEntryPoint do SecurityConfig
        return ResponseEntity.ok(new AuthResponse(jwt.getTokenValue(), jwt.getExpiresAt(), dto));
    }

    // true se o campo não veio ou se veio só com espaços ("" ou "   ")
    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
