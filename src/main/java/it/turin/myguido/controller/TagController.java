package it.turin.myguido.controller;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.Tag;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.payload.response.TagResponse;
import it.turin.myguido.repository.TagRepository;

@RestController
@Validated
public class TagController {
	
	@Autowired TagRepository tagRepository;

	@PostMapping("private/create-tag")
	@PreAuthorize("hasRole ('ADMIN')")
	public ResponseEntity<ApiResponseCustom> createTag (
			@RequestParam @NotNull @NotBlank @NotEmpty String tagName,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Tag> tg = tagRepository.findByTagName(tagName.toUpperCase());
		if(tg.isPresent() && tg.get().getIsActive()) {
			response.setMsg("Tag already exists");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		Tag tag = new Tag();
		tag.setTagName(tagName.toUpperCase());
		tagRepository.save(tag);
		response.setMsg("Tag created");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-tags")
	@PreAuthorize("hasRole ('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getTags (
			HttpServletRequest request
			){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		List<Tag> tags = tagRepository.findAll();
		if(tags.isEmpty()) {
			response.setMsg("Tags not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		response.setMsg(tags);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-active-tags")
	@PreAuthorize("hasRole ('USER') or hasRole ('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getActiveTags (
			HttpServletRequest request
			){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		List<TagResponse> tags = tagRepository.findActiveTags();
		if(tags.isEmpty()) {
			response.setMsg("Tags not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		response.setMsg(tags);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@DeleteMapping("private/delete-tag")
	@PreAuthorize("hasRole ('ADMIN') ")
	@Transactional
	public ResponseEntity<ApiResponseCustom> deleteTag (
			@RequestParam @NotNull Long tagId,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new  ResponseEntityHandler(request);
		Optional<Tag> tag = tagRepository.findById(tagId);
		if(!tag.isPresent()) {
			response.setMsg("Tag not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		if(!tag.get().getIsActive()) {
			response.setMsg("Tag already cancelled");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		tag.get().setIsActive(false);
		response.setMsg("Tag deleted");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@PutMapping("private/update-tag")
	@PreAuthorize("hasRole ('ADMIN') ")
	@Transactional
	public ResponseEntity<ApiResponseCustom> updateTag (
			@RequestParam @NotNull Long tagId,
			@RequestParam @NotNull @NotBlank @NotEmpty String newTagName,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Tag> tag = tagRepository.findById(tagId);
		if(!tag.isPresent() || !tag.get().getIsActive()) {
			response.setMsg("Tag not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		tag.get().setTagName(newTagName.toUpperCase());
		response.setMsg("Tag updated");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@PutMapping("private/activate-tag")
	@PreAuthorize("hasRole ('ADMIN') ")
	@Transactional
	public ResponseEntity<ApiResponseCustom> activateTag (
			@RequestParam @NotNull Long tagId,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new  ResponseEntityHandler(request);
		Optional<Tag> tag = tagRepository.findById(tagId);
		if(!tag.isPresent()) {
			response.setMsg("Tag not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		if(tag.get().getIsActive()) {
			response.setMsg("Tag already active");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		tag.get().setIsActive(true);
		response.setMsg("Tag deleted");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
}
