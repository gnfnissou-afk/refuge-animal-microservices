package tn.episo.refuge.auth.web;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.episo.refuge.auth.dto.AuthResponse;
import tn.episo.refuge.auth.dto.SigninRequest;
import tn.episo.refuge.auth.dto.SignupRequest;
import tn.episo.refuge.auth.service.AuthService;

import java.util.Map;

/**
 * Couche présentation. Elle reçoit des DTO, appelle la couche métier, et ne manipule pas l'entité UserAccount.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/signin")
    public AuthResponse signin(@Valid @RequestBody SigninRequest request) {
        return authService.signin(request);
    }

    /** Route protégée : utile pendant la démonstration pour prouver que le JWT est accepté. */
    @GetMapping("/me")
    public Map<String, String> me(Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return Map.of("username", authentication.getName(), "role", role);
    }
}
