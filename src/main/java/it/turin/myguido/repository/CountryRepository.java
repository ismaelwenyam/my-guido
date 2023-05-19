package it.turin.myguido.repository;

import java.util.Optional;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Country;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
	Optional<Country> findByCountryName(@NotEmpty @NotBlank @NotNull String countryName);

	boolean existsByCountryName(String countryName);

	Optional<Country> findByCountryCode(String countryCode);
}
