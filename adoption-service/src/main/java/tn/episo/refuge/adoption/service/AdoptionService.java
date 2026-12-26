package tn.episo.refuge.adoption.service;

import java.time.Instant;
import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;
import tn.episo.refuge.adoption.client.AnimalClient;
import tn.episo.refuge.adoption.client.AnimalClientDto;
import tn.episo.refuge.adoption.client.AnimalStatusClientRequest;
import tn.episo.refuge.adoption.client.RefugeClient;
import tn.episo.refuge.adoption.dto.AdoptionRequest;
import tn.episo.refuge.adoption.dto.AdoptionResponse;
import tn.episo.refuge.adoption.entity.Adoption;
import tn.episo.refuge.adoption.entity.AdoptionStatus;
import tn.episo.refuge.adoption.event.AdoptionDecisionEvent;
import tn.episo.refuge.adoption.repository.AdoptionRepository;
import tn.episo.refuge.adoption.web.ApiException;

@Service
public class AdoptionService {

    private final AdoptionRepository adoptions;
    private final AnimalClient animalClient;
    private final RefugeClient refugeClient;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public AdoptionService(
            AdoptionRepository adoptions,
            AnimalClient animalClient,
            RefugeClient refugeClient,
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbit.exchange}") String exchange,
            @Value("${app.rabbit.routing-key}") String routingKey) {
        this.adoptions = adoptions;
        this.animalClient = animalClient;
        this.refugeClient = refugeClient;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Transactional(readOnly = true)
    public List<AdoptionResponse> findVisible(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        List<Adoption> result = admin
                ? adoptions.findAll()
                : adoptions.findByDemandeurUsername(authentication.getName());
        return result.stream().map(this::toResponse).toList();
    }

    /**
     * Création d'une demande.
     * Communication synchrone obligatoire : on ne peut pas enregistrer la demande
     * tant que l'animal et son refuge n'ont pas été vérifiés auprès des autres services.
     */
    @Transactional
    public AdoptionResponse create(AdoptionRequest request, Authentication authentication) {
        AnimalClientDto animal = fetchAnimal(request.animalId());
        if (!"DISPONIBLE".equals(animal.statut())) {
            throw new ApiException(409, "Cet animal n'est pas disponible à l'adoption.");
        }
        if (adoptions.existsByAnimalIdAndStatut(animal.id(), AdoptionStatus.EN_ATTENTE)) {
            throw new ApiException(409, "Une demande est déjà en cours pour cet animal.");
        }
        fetchRefuge(animal.refugeId());

        // L'animal passe en cours d'adoption pour bloquer une seconde demande concurrente.
        animalClient.changeStatus(animal.id(), new AnimalStatusClientRequest("EN_COURS_ADOPTION"));

        Adoption adoption = new Adoption();
        adoption.setAnimalId(animal.id());
        adoption.setRefugeId(animal.refugeId());
        adoption.setDemandeurUsername(authentication.getName());
        adoption.setDemandeurEmail(request.demandeurEmail());
        adoption.setTelephone(request.telephone());
        adoption.setMotivation(request.motivation());
        adoption.setStatut(AdoptionStatus.EN_ATTENTE);
        return toResponse(adoptions.save(adoption));
    }

    /**
     * Décision d'un administrateur.
     * Le changement de statut de l'animal reste synchrone, car la cohérence métier l'exige immédiatement.
     * La notification, elle, est asynchrone : l'envoi d'e-mail ne doit pas bloquer la décision.
     */
    @Transactional
    public AdoptionResponse decide(Long id, AdoptionStatus decision) {
        if (decision != AdoptionStatus.APPROUVEE && decision != AdoptionStatus.REFUSEE) {
            throw new ApiException(400, "La décision doit être APPROUVEE ou REFUSEE.");
        }
        Adoption adoption = adoptions.findById(id)
                .orElseThrow(() -> new ApiException(404, "Demande d'adoption introuvable."));
        if (adoption.getStatut() != AdoptionStatus.EN_ATTENTE) {
            throw new ApiException(409, "Cette demande a déjà été traitée.");
        }

        AnimalClientDto animal = fetchAnimal(adoption.getAnimalId());
        if (decision == AdoptionStatus.APPROUVEE) {
            animalClient.changeStatus(animal.id(), new AnimalStatusClientRequest("ADOPTE"));
        } else {
            animalClient.changeStatus(animal.id(), new AnimalStatusClientRequest("DISPONIBLE"));
        }

        adoption.setStatut(decision);
        adoption.setDateDecision(Instant.now());
        Adoption saved = adoptions.save(adoption);

        rabbitTemplate.convertAndSend(exchange, routingKey, new AdoptionDecisionEvent(
                saved.getId(),
                saved.getAnimalId(),
                animal.nom(),
                saved.getDemandeurEmail(),
                decision.name()));
        return toResponse(saved);
    }

    private AnimalClientDto fetchAnimal(Long animalId) {
        try {
            return animalClient.getAnimal(animalId);
        } catch (FeignException.NotFound ex) {
            throw new ApiException(404, "Animal introuvable.");
        }
    }

    private void fetchRefuge(Long refugeId) {
        try {
            refugeClient.getRefuge(refugeId);
        } catch (FeignException.NotFound ex) {
            throw new ApiException(404, "Le refuge associé à cet animal est introuvable.");
        }
    }

    private AdoptionResponse toResponse(Adoption adoption) {
        return new AdoptionResponse(adoption.getId(), adoption.getAnimalId(), adoption.getRefugeId(),
                adoption.getDemandeurUsername(), adoption.getDemandeurEmail(), adoption.getTelephone(),
                adoption.getMotivation(), adoption.getStatut(), adoption.getDateDemande(), adoption.getDateDecision());
    }
}
