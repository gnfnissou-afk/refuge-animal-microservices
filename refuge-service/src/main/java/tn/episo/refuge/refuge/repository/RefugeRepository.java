package tn.episo.refuge.refuge.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.episo.refuge.refuge.entity.Refuge;

public interface RefugeRepository extends JpaRepository<Refuge, Long> {
}
