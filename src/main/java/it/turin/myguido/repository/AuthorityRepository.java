package it.turin.myguido.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Authority;
import it.turin.myguido.entity.AuthorityName;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, Long> {

	Optional<Authority> findByAuthorityName(AuthorityName roleSuperadmin);
}
