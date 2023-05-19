package it.turin.myguido.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.PackageCost;

@Repository
public interface PackageCostRepository extends JpaRepository<PackageCost, Long> {

}
