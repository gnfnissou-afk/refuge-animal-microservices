package tn.episo.refuge.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée unique de la plateforme.
 * Aucune route n'est écrite en dur : le Discovery Locator crée une route
 * par service enregistré dans Eureka, par exemple /animal-service/**.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
