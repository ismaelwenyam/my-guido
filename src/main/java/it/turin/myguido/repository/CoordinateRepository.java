package it.turin.myguido.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Coordinate;
import it.turin.myguido.payload.response.CoordinateResponse;

@Repository
public interface CoordinateRepository extends JpaRepository<Coordinate, Long> {

	@Query("SELECT DISTINCT new it.turin.myguido.payload.response.CoordinateResponse ( "
			+ "crds.coordinateId, "
			+ "crds.latitude, "
			+ "crds.longitude ) "
			+ "FROM Package p "
			+ "INNER JOIN p.coordinates crds "
			+ "WHERE p.packageId = :packageId "
			+ "AND p.isActive = true AND crds.isValid = true "
			+ "ORDER BY crds.coordinateId ASC ")
	List<CoordinateResponse> getCoordinateResponse (Long packageId);
}
