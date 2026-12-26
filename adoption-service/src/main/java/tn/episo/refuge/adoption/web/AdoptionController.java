package tn.episo.refuge.adoption.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.episo.refuge.adoption.dto.AdoptionDecisionRequest;
import tn.episo.refuge.adoption.dto.AdoptionRequest;
import tn.episo.refuge.adoption.dto.AdoptionResponse;
import tn.episo.refuge.adoption.service.AdoptionService;

@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @GetMapping
    public List<AdoptionResponse> list(Authentication authentication) {
        return adoptionService.findVisible(authentication);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdoptionResponse create(@Valid @RequestBody AdoptionRequest request, Authentication authentication) {
        return adoptionService.create(request, authentication);
    }

    @PutMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public AdoptionResponse decide(@PathVariable Long id, @Valid @RequestBody AdoptionDecisionRequest request) {
        return adoptionService.decide(id, request.statut());
    }
}
