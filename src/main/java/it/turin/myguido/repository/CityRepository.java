package it.turin.myguido.repository;

import java.util.List;
import java.util.Optional;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.City;
import it.turin.myguido.payload.response.CityResponse;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {

Optional<CityResponse> findByCityName(String cityName);

	
	@Query(value = "SELECT new it.turin.myguido.payload.response.CityResponse("
			+ "c.cityId, "
			+ "c.cityName, "
			+ "co.countryName, "
			+ "co.countryCode) "
			+ "FROM City c "
			+ "INNER JOIN Country co ON co.countryId = c.country.countryId "
			+ "WHERE co.countryName = :countryName")
	List<CityResponse> getCitiesFromCountry(@Param("countryName")String countryName);


	@Query(value = "SELECT new it.turin.myguido.payload.response.CityResponse("
			+ "c.cityId, "
			+ "c.cityName, "
			+ "co.countryName,"
			+ "co.countryCode) "
			+ "FROM City c "
			+ "INNER JOIN Country co ON co.countryId = c.country.countryId ")
	List<CityResponse> getCities();


	boolean existsByCityName(@NotEmpty @NotBlank @NotNull String cityName);
	
	@Query(nativeQuery = true)
	Optional<CityResponse> getCityResponseMapping(
			@Param("pattern") String pattern,
			@Param("caseSensitivity") String caseSensitivity
			);

	@Query(value = "SELECT new it.turin.myguido.payload.response.CityResponse("
			+ "c.cityId, "
			+ "c.cityName, "
			+ "co.countryName, "
			+ "co.countryCode) "
			+ "FROM City c "
			+ "INNER JOIN Country co ON co.countryId = c.country.countryId "
			+ "WHERE c.cityName = :cityName")
	Optional<CityResponse> getCityByName(@NotNull String cityName);
}
