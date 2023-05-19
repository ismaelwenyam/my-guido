package it.turin.myguido.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Tag;
import it.turin.myguido.payload.response.TagResponse;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

	boolean existsByTagName(String upperCase);

	Optional<Tag> findByTagName(@NotNull @NotBlank @NotEmpty String tagName);	
	
	@Query(value = "SELECT new it.turin.myguido.payload.response.TagResponse ( "
			+ "t.tagId, "
			+ "t.tagName ) "
			+ "FROM Tag t "
			+ "WHERE t.isActive = true")
	List<TagResponse> findActiveTags ();
	
	List<Tag> findByTagIdInAndIsActiveTrue(List<Long> tags);
	
	List<Tag> findByTagIdInAndIsActiveTrue(Set<Long> tags);
	
	@Query(value = "SELECT DISTINCT new it.turin.myguido.payload.response.TagResponse ( "
			+ "tgs.tagId, "
			+ "tgs.tagName )"
			+ "FROM Package p "
			+ "INNER JOIN p.tags tgs "
			+ "WHERE p.packageId = :packageId "
			+ "AND p.isActive = true AND tgs.isActive = true ")
	List<TagResponse> getTagResponse (Long packageId);

}
