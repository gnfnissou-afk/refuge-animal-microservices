package tn.episo.refuge.refuge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"tn.episo.refuge.refuge", "tn.episo.refuge.security"})
public class RefugeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RefugeServiceApplication.class, args);
    }
}
