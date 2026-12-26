package tn.episo.refuge.animal.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.episo.refuge.animal.dto.AnimalRequest;
import tn.episo.refuge.animal.dto.AnimalResponse;
import tn.episo.refuge.animal.entity.Animal;
import tn.episo.refuge.animal.entity.AnimalStatus;
import tn.episo.refuge.animal.repository.AnimalRepository;
import tn.episo.refuge.animal.web.ApiException;

/**
 * Couche métier du micro-service animal.
 * Le pattern DTO est appliqué ici : les méthodes publiques reçoivent et renvoient des records,
 * jamais l'entité Animal.
 */
@Service
public class AnimalService {

    private final AnimalRepository animals;

    public AnimalService(AnimalRepository animals) {
        this.animals = animals;
    }

    @Transactional(readOnly = true)
    public List<AnimalResponse> findAll(AnimalStatus statut) {
        List<Animal> result = statut == null ? animals.findAll() : animals.findByStatut(statut);
        return result.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AnimalResponse findById(Long id) {
        return toResponse(get(id));
    }

    @Transactional
    public AnimalResponse create(AnimalRequest request) {
        Animal animal = new Animal();
        apply(animal, request);
        animal.setStatut(AnimalStatus.DISPONIBLE);
        return toResponse(animals.save(animal));
    }

    @Transactional
    public AnimalResponse update(Long id, AnimalRequest request) {
        Animal animal = get(id);
        apply(animal, request);
        return toResponse(animal);
    }

    /**
     * Changement de statut appelé par adoption-service après une demande ou une décision.
     * Les transitions sont contrôlées pour éviter qu'un animal déjà adopté redevienne disponible par erreur.
     */
    @Transactional
    public AnimalResponse changeStatus(Long id, AnimalStatus newStatus) {
        Animal animal = get(id);
        AnimalStatus current = animal.getStatut();
        boolean allowed = (current == AnimalStatus.DISPONIBLE && newStatus == AnimalStatus.EN_COURS_ADOPTION)
                || (current == AnimalStatus.EN_COURS_ADOPTION && newStatus == AnimalStatus.ADOPTE)
                || (current == AnimalStatus.EN_COURS_ADOPTION && newStatus == AnimalStatus.DISPONIBLE);
        if (!allowed) {
            throw new ApiException(409, "Transition de statut refusée : " + current + " -> " + newStatus);
        }
        animal.setStatut(newStatus);
        return toResponse(animal);
    }

    @Transactional
    public void delete(Long id) {
        if (!animals.existsById(id)) {
            throw new ApiException(404, "Animal introuvable.");
        }
        animals.deleteById(id);
    }

    private Animal get(Long id) {
        return animals.findById(id).orElseThrow(() -> new ApiException(404, "Animal introuvable."));
    }

    private void apply(Animal animal, AnimalRequest request) {
        animal.setNom(request.nom());
        animal.setEspece(request.espece());
        animal.setRace(request.race());
        animal.setAge(request.age());
        animal.setSexe(request.sexe());
        animal.setRefugeId(request.refugeId());
        animal.setDescription(request.description());
    }

    private AnimalResponse toResponse(Animal animal) {
        return new AnimalResponse(animal.getId(), animal.getNom(), animal.getEspece(), animal.getRace(),
                animal.getAge(), animal.getSexe(), animal.getStatut(), animal.getRefugeId(),
                animal.getDescription(), animal.getCreatedAt());
    }
}
