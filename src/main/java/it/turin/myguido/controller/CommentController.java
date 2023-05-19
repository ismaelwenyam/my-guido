package it.turin.myguido.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.Authority;
import it.turin.myguido.entity.AuthorityName;
import it.turin.myguido.entity.Comment;
import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.request.CommentRequest;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.AuthorityRepository;
import it.turin.myguido.repository.CommentRepository;
import it.turin.myguido.repository.PackageRepository;
import it.turin.myguido.service.UserService;

@RestController
@Validated
public class CommentController {
	
	@Autowired 
	PackageRepository packageRepository;
	
	@Autowired
	UserService userService;
	
	@Autowired CommentRepository commentRepository;
	
	@Autowired AuthorityRepository authorityRepository;

	@PostMapping("private/add-comment")
	@PreAuthorize("hasRole ('USER')")
	@Transactional
	public ResponseEntity<ApiResponseCustom> addComment (
			@RequestBody  @Valid CommentRequest commentRequest,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		Optional<Package> pack = packageRepository.findById(commentRequest.getPackageId());
		if(!pack.isPresent()) {
			response.setMsg("Package not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		User user = userService.getAuthenticatedUser();
		
		Comment comment = new Comment();
		comment.setComment(commentRequest.getComment());
		comment.setCommentAuthor(user);
		comment.setPack(pack.get());
		commentRepository.save(comment);
		if(commentRequest.getRefersTo() > 0) {
			Optional<Comment> refersTo = commentRepository.findById(commentRequest.getRefersTo());
			if(!refersTo.isPresent() || commentRequest.getPackageId() != refersTo.get().getPack().getPackageId()) {
				response.setMsg("Comment (father) not found");
				response.setStatus(HttpStatus.NOT_FOUND);
				return response.getResponseEntity();
			}
			comment.getCommentRefersTo().add(refersTo.get());
		}
		response.setMsg("Comment added");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@DeleteMapping("private/delete-comment")
	@PreAuthorize("hasRole('ADMIN') or hasRole ('USER') ")
	@Transactional
	public ResponseEntity<ApiResponseCustom> deleteComment (
			@RequestParam @NotNull Long commentId,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Authority> auth = authorityRepository.findByAuthorityName(AuthorityName.ROLE_ADMIN);
		User user = userService.getAuthenticatedUser();
		if(user.getAuthorities().contains(auth.get())) {
			Optional<Comment> comment = commentRepository.findById(commentId);
			if(!comment.isPresent()) {
				response.setMsg("Comment not found");
				response.setStatus(HttpStatus.NOT_FOUND);
				return response.getResponseEntity();
			}
			comment.get().setIsActive(false);
			response.setMsg("Comment cancelled");
			response.setStatus(HttpStatus.OK);
			return response.getResponseEntity();
		}
		Optional<Comment> comment = commentRepository.findById(commentId);
		if(comment.get().getCommentAuthor().getUserId() != user.getUserId()) {
			response.setMsg("You can't delete this comment, it's not yours");
			response.setStatus(HttpStatus.FORBIDDEN);
			return response.getResponseEntity();
		}
		comment.get().setIsActive(true);
		response.setMsg("Comment cancelled");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
}
