package tn.episo.refuge.animal.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.episo.refuge.animal.dto.AnimalRequest;
import tn.episo.refuge.animal.dto.AnimalResponse;
import tn.episo.refuge.animal.dto.AnimalStatusRequest;
import tn.episo.refuge.animal.entity.AnimalStatus;
import tn.episo.refuge.animal.service.AnimalService;

@RestController
@RequestMapping("/api/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping
    public List<AnimalResponse> list(@RequestParam(required = false) AnimalStatus statut) {
        return animalService.findAll(statut);
    }

    @GetMapping("/{id}")
    public AnimalResponse get(@PathVariable Long id) {
        return animalService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AnimalResponse create(@Valid @RequestBody AnimalRequest request) {
        return animalService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AnimalResponse update(@PathVariable Long id, @Valid @RequestBody AnimalRequest request) {
        return animalService.update(id, request);
    }

    /**
     * Appelé de façon synchrone par adoption-service (OpenFeign).
     * Tout utilisateur authentifié peut déclencher la transition, car la demande d'adoption
     * est faite par un ADOPTANT ; les règles de transition restent dans la couche métier.
     */
    // PUT plutôt que PATCH : le client HTTP par défaut d'OpenFeign ne supporte pas PATCH.
    @PutMapping("/{id}/statut")
    public AnimalResponse changeStatus(@PathVariable Long id, @Valid @RequestBody AnimalStatusRequest request) {
        return animalService.changeStatus(id, request.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        animalService.delete(id);
    }
}
