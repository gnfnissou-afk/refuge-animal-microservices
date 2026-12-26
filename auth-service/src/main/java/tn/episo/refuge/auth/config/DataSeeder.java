package tn.episo.refuge.auth.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.episo.refuge.auth.entity.Role;
import tn.episo.refuge.auth.entity.UserAccount;
import tn.episo.refuge.auth.repository.UserAccountRepository;

/**
 * Comptes de démonstration, créés seulement s'ils n'existent pas.
 * admin / Admin123!   et   sami / Sami123!
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserAccountRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createIfMissing("admin", "admin@refuges.local", "Admin123!", Role.ADMIN);
        createIfMissing("sami", "sami@refuges.local", "Sami123!", Role.ADOPTANT);
    }

    private void createIfMissing(String username, String email, String rawPassword, Role role) {
        if (users.existsByUsername(username)) {
            return;
        }
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        users.save(user);
    }
}
