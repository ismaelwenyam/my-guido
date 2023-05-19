package it.turin.myguido.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByUserName(String username);
	boolean existsByUserEmail(String email);
	Optional<User> findByUserNameOrUserEmail(String usernameOrEmail, String usernameOrEmail2);
	Optional<User> findByUserName(String username);
}
