package tn.episo.refuge.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Micro-service de sécurité : inscription, connexion et émission du JWT.
 */
@SpringBootApplication(scanBasePackages = {"tn.episo.refuge.auth", "tn.episo.refuge.security"})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
