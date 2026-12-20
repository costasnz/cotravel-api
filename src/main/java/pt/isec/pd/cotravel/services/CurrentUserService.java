package pt.isec.pd.cotravel.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pt.isec.pd.cotravel.entities.User;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.repositories.UserRepository;

/**
 * Utilizador autenticado no pedido atual.
 * O "sub" do JWT é o email (ver TokenService e UserAuthenticationProvider).
 */
@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Só pode ser chamado dentro de uma transação (devolve uma entidade gerida). */
    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null)
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Missing, invalid or expired token.");
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Missing, invalid or expired token."));
    }
}
