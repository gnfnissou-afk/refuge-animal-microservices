package tn.episo.refuge.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Config Server en profil "native" : les fichiers YAML sont lus dans le dossier config-repo.
 * Les autres services récupèrent leur configuration au démarrage via http://localhost:8888.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
