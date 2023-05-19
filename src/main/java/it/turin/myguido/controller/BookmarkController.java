package it.turin.myguido.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.Bookmark;
import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.BookmarkRepository;
import it.turin.myguido.repository.PackageRepository;
import it.turin.myguido.service.UserService;

@RestController
@Validated
public class BookmarkController {

	@Autowired PackageRepository packageRepository;
	@Autowired UserService userService;
	@Autowired BookmarkRepository bookmarkRepository;
	
	
	@PutMapping("private/add-package-to-bookmark")
	@PreAuthorize("hasRole ('USER')")
	@Transactional
	public ResponseEntity<ApiResponseCustom> addPackageToBookmark (
			HttpServletRequest request,
			@RequestParam @NotNull Long packageId) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		User user = userService.getAuthenticatedUser();
		Optional<Package> pack = packageRepository.findById(packageId);
		if(!pack.isPresent()) {
			response.setStatus(HttpStatus.NOT_FOUND);
			response.setMsg("Package not found");
			return response.getResponseEntity();
		}
		Optional<Bookmark> bookmrk = bookmarkRepository.findByUserAndPackAndIsActiveFalse(user, pack.get());
		if(!bookmrk.isPresent()) {
			Bookmark bookmark  = new Bookmark();
			bookmark.setUser(user);
			bookmark.setPack(pack.get());
			bookmarkRepository.save(bookmark);
			response.setStatus(HttpStatus.OK);
			response.setMsg("Bookmark added");
			return response.getResponseEntity();
		}
		bookmrk.get().setActive(true);
		response.setStatus(HttpStatus.OK);
		response.setMsg("Bookmark updated");
		return response.getResponseEntity();
	}
	
	@PutMapping("private/delete-package-from-bookmark")
	@PreAuthorize("hasRole ('USER')")
	@Transactional
	public ResponseEntity<ApiResponseCustom> deletePackageFromBookmark (
			HttpServletRequest request,
			@RequestParam @NotNull Long packageId) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		User user = userService.getAuthenticatedUser();
		Optional<Package> pack = packageRepository.findById(packageId);
		if(!pack.isPresent()) {
			response.setStatus(HttpStatus.NOT_FOUND);
			response.setMsg("Package not found");
			return response.getResponseEntity();
		}
		Optional<Bookmark> bookmrk = bookmarkRepository.findByUserAndPackAndIsActiveTrue(user, pack.get());
		bookmrk.get().setActive(false);
		response.setStatus(HttpStatus.OK);
		response.setMsg("Bookmark deleted");
		return response.getResponseEntity();
	}
	
	@GetMapping("private/check-if-package-bookmarked")
	@PreAuthorize("hasRole ('USER')")
	public ResponseEntity<ApiResponseCustom> checkIfPackageIsBookmarked (
			HttpServletRequest request,
			@RequestParam @NotNull Long packageId
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		User user = userService.getAuthenticatedUser();
		Optional<Package> pack = packageRepository.findById(packageId);
		if(!pack.isPresent()) {
			response.setStatus(HttpStatus.NOT_FOUND);
			response.setMsg("Package not found");
			return response.getResponseEntity();
		}
		if(bookmarkRepository.existsByUserAndPackAndIsActiveTrue(user,pack.get())) {
			response.setStatus(HttpStatus.OK);
			response.setMsg(true);
			return response.getResponseEntity();
		}
		response.setStatus(HttpStatus.OK);
		response.setMsg(false);
		return response.getResponseEntity();
	}
}
