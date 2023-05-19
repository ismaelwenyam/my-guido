package it.turin.myguido.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Media;

@Repository
public interface MediaRepository extends JpaRepository<Media, Long> {

	Optional<Media> findByFileName(String userName);

}
