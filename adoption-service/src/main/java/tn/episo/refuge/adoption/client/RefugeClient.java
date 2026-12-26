package tn.episo.refuge.adoption.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Deuxième appel synchrone : on vérifie que le refuge de l'animal existe encore. */
@FeignClient(name = "refuge-service")
public interface RefugeClient {

    @GetMapping("/api/refuges/{id}")
    RefugeClientDto getRefuge(@PathVariable("id") Long id);
}
