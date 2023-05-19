package it.turin.myguido.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Bookmark;
import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.User;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

	Optional<Bookmark> findByUserAndPack(User user, Package pack);

	Optional<Bookmark> findByUserAndPackAndIsActiveTrue(User user, Package pack);

	Optional<Bookmark> findByUserAndPackAndIsActiveFalse(User user, Package pack);

	boolean existsByUserAndPackAndIsActiveTrue(User user, Package package1);		

}
