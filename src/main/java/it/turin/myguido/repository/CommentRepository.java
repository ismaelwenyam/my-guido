package it.turin.myguido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import it.turin.myguido.entity.Comment;
import it.turin.myguido.payload.response.CommentResponse;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

	@Query(value = "SELECT DISTINCT new it.turin.myguido.payload.response.CommentResponse ("
			+ "c.commentId, "
			+ "c.comment, "
			+ "c.commentAuthor.userId ) "
			+ "FROM Comment c "
			+ "WHERE c.pack.packageId = :packageId AND c.isActive = true")
	List <CommentResponse> getCommentResponse (Long packageId);
}
