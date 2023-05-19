package it.turin.myguido.repository;

import java.util.Date;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import it.turin.myguido.entity.City;
import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.Tag;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.PackageResponse;

@Repository
public interface PackageRepository extends JpaRepository<Package, Long> {

	List<Package> findByPackageOwner(User packageOwner);
	

	@Query("SELECT DISTINCT new it.turin.myguido.payload.response.PackageResponse ("
			+ "p.packageId, "
			+ "p.packageTitle, "
			+ "p.packageDescription, "
			+ "pc.price, "
			+ "c.cityName ,"
			+ "(SELECT COALESCE(ROUND(AVG(r.rate),2),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS avg , "
			+ "(SELECT COALESCE(COUNT(r),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS ratingCount )"
			+ "FROM Package p "
			+ "INNER JOIN PackageCost pc ON pc = p.packageCost "
			+ "INNER JOIN City c ON c = p.city "
			+ "WHERE pc.endDate > :today "
			+ "AND c = :city AND p.packageOwner = :user AND p.isActive = true")
	List<PackageResponse> getPackageResponse(User user, Date today, City city);
	
	@Query("SELECT DISTINCT new it.turin.myguido.payload.response.PackageResponse ("
			+ "p.packageId, "
			+ "p.packageTitle, "
			+ "p.packageDescription, "
			+ "pc.price, "
			+ "c.cityName, "
			+ "(SELECT COALESCE(ROUND(AVG(r.rate),2),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS average , "
			+ "(SELECT COALESCE(COUNT(r),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS ratingCount )"
			+ "FROM Package p "
			+ "INNER JOIN PackageCost pc ON pc = p.packageCost "
			+ "INNER JOIN City c ON c = p.city "
			+ "INNER JOIN p.tags tgs "
			+ "WHERE pc.endDate > :today "
			+ "AND c = :city AND p.isActive = true "
			+ "AND tgs IN (:tags) "
			+ "ORDER BY average DESC ")
	List<PackageResponse> getPackageResponseByUser(Date today, City city, List<Tag> tags);


	boolean existsByPackageTitle(@NotNull String packageTitle);


	boolean existsByPackageTitleIgnoreCase(@NotNull @NotBlank @NotEmpty String packageTitle);
	
	
	
	
	
	@Query("SELECT DISTINCT new it.turin.myguido.payload.response.PackageResponse ("
			+ "p.packageId, "
			+ "p.packageTitle, "
			+ "p.packageDescription, "
			+ "pc.price, "
			+ "c.cityName, "
			+ "(SELECT COALESCE(ROUND(AVG(r.rate),2),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS average , "
			+ "(SELECT COALESCE(COUNT(r),0) FROM Rating r WHERE r.ratingId.pack = p AND r.ratingId.rater.enabled = true) AS ratingCount )"
			+ "FROM Package p "
			+ "INNER JOIN Bookmark b ON b.pack = p "
			+ "INNER JOIN User u ON u = b.user "
			+ "INNER JOIN PackageCost pc ON pc = p.packageCost "
			+ "INNER JOIN City c ON c = p.city "
			+ "WHERE b.isActive = true "
			+ "AND pc.endDate > :today "
			+ "AND u = :user "
			+ "ORDER BY average DESC ")
	List<PackageResponse> getPackageBookmarkedByUser (Date today,User user);
	
	/*+ "b.isActive, "
	 * 			+ "LEFT JOIN Bookmark b ON b.pack = p "
	 */
	
	/*
	+ "CASE WHEN b.isActive IS NOT NULL THEN "
	+ "			IF(b.isActive = 0, 1, 0) "
	+ "		WHEN b.isActive IS NULL THEN 0 END , "
	*/
	
	
	
}
