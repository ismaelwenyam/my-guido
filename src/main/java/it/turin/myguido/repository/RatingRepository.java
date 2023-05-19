package it.turin.myguido.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Rating;
import it.turin.myguido.entity.RatingId;

@Repository
public interface RatingRepository extends JpaRepository<Rating, RatingId> {

}
