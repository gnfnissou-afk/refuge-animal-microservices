package tn.episo.refuge.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.episo.refuge.auth.dto.AuthResponse;
import tn.episo.refuge.auth.dto.SigninRequest;
import tn.episo.refuge.auth.dto.SignupRequest;
import tn.episo.refuge.auth.entity.Role;
import tn.episo.refuge.auth.entity.UserAccount;
import tn.episo.refuge.auth.repository.UserAccountRepository;
import tn.episo.refuge.auth.web.ApiException;

@Service
public class AuthService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtIssuer jwtIssuer;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtIssuer jwtIssuer) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtIssuer = jwtIssuer;
    }

    /** Inscription publique : le compte créé reçoit toujours le rôle ADOPTANT. */
    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new ApiException(409, "Ce nom d'utilisateur est déjà pris.");
        }
        if (users.existsByEmail(request.email())) {
            throw new ApiException(409, "Cet e-mail est déjà utilisé.");
        }
        UserAccount user = new UserAccount();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ADOPTANT);
        users.save(user);
        return toResponse(user);
    }

    /** Connexion : on compare le mot de passe au hash, puis on émet un JWT. */
    @Transactional(readOnly = true)
    public AuthResponse signin(SigninRequest request) {
        UserAccount user = users.findByUsername(request.username())
                .orElseThrow(() -> new ApiException(401, "Identifiants incorrects."));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ApiException(401, "Identifiants incorrects.");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(UserAccount user) {
        return new AuthResponse(jwtIssuer.issue(user), "Bearer", user.getUsername(), user.getRole().name(),
                jwtIssuer.getExpirationMs());
    }
}
