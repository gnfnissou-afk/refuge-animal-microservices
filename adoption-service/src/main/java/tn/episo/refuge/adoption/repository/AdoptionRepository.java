package tn.episo.refuge.adoption.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.episo.refuge.adoption.entity.Adoption;
import tn.episo.refuge.adoption.entity.AdoptionStatus;

public interface AdoptionRepository extends JpaRepository<Adoption, Long> {

    List<Adoption> findByDemandeurUsername(String demandeurUsername);

    boolean existsByAnimalIdAndStatut(Long animalId, AdoptionStatus statut);
}
