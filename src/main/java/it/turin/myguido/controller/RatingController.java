package it.turin.myguido.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.Rating;
import it.turin.myguido.entity.RatingId;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.PackageRepository;
import it.turin.myguido.repository.RatingRepository;
import it.turin.myguido.service.UserService;

@RestController
@Validated
public class RatingController {
	
	@Autowired PackageRepository packageRepository;
	@Autowired UserService userService;
	@Autowired RatingRepository ratingRepository;

	@PostMapping("private/rate-package")
	@PreAuthorize("hasRole ('USER') ")
	public ResponseEntity<ApiResponseCustom> ratePackage (
			@RequestParam @NotNull Long packageId,
			@RequestParam @NotNull @Min(1) @Max(5) @Digits(integer = 1,fraction = 2) int vote,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Package> pack = packageRepository.findById(packageId);
		if(!pack.isPresent()) {
			response.setMsg("Package not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		User rater = userService.getAuthenticatedUser();
		/*
		 * TODO To check if a user can rate is own package
		 * 
		 * if (pack.get().getPackageOwner().equals(rater)) {
			response.setMsg("You can't rate your own package");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}*/
		RatingId ratingId = new RatingId(rater, pack.get());
		Rating rating = new Rating();
		rating.setRatingId(ratingId);
		rating.setRate(vote);
		
		try {
			ratingRepository.save(rating);
		} catch (Exception e) {
			if(e instanceof JpaSystemException) {
				response.setMsg(e.getCause().getCause().getLocalizedMessage());
				response.setStatus(HttpStatus.BAD_REQUEST);
				return response.getResponseEntity();
			}
		}
		response.setMsg("Rating added");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	
}
