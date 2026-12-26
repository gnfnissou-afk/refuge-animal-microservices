package tn.episo.refuge.animal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.episo.refuge.animal.entity.Animal;
import tn.episo.refuge.animal.entity.AnimalStatus;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    List<Animal> findByStatut(AnimalStatus statut);
}
