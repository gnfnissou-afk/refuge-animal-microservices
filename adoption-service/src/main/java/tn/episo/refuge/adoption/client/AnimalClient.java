package tn.episo.refuge.adoption.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Client synchrone OpenFeign.
 * Le nom "animal-service" est résolu par Eureka : aucune URL ni aucun port n'est écrit en dur.
 */
@FeignClient(name = "animal-service")
public interface AnimalClient {

    @GetMapping("/api/animals/{id}")
    AnimalClientDto getAnimal(@PathVariable("id") Long id);

    @PutMapping("/api/animals/{id}/statut")
    AnimalClientDto changeStatus(@PathVariable("id") Long id, @RequestBody AnimalStatusClientRequest request);
}
