package pt.isec.pd.cotravel.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.repositories.UserRepository;

@RestController
public class MeController implements MeOperations {
    private final UserRepository userRepository;

    public MeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ResponseEntity<UserResponse> getMe(Authentication authentication) {
        // o "sub" do token é o email (vê o registo: o token foi criado com user.getEmail())
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found."));   // token válido mas o user já não existe: o Henrique pede 401

        UserResponse dto = new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(),
                user.getEmail(), user.getGeneralRestrictions(), user.getCreatedAt());
        return ResponseEntity.ok(dto);
    }

    @Override
    public ResponseEntity<ProfileRestrictions> getMyRestrictions() {
        throw ApiException.notImplemented(); // #4
    }

    @Override
    public ResponseEntity<ProfileRestrictions> updateMyRestrictions(@RequestBody ProfileRestrictions body) {
        throw ApiException.notImplemented(); // #5
    }
}
