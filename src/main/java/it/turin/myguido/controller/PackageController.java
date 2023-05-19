package it.turin.myguido.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import javax.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.City;
import it.turin.myguido.entity.Coordinate;
import it.turin.myguido.entity.Package;
import it.turin.myguido.entity.PackageCost;
import it.turin.myguido.entity.Tag;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.request.CreatePackageRequest;
import it.turin.myguido.payload.request.PackageRequest;
import it.turin.myguido.payload.request.UpdateCoordinateRequest;
import it.turin.myguido.payload.request.UpdatePackageRequest;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.PackageCoordinateResponse;
import it.turin.myguido.payload.response.PackageResponse;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.CityRepository;
import it.turin.myguido.repository.CommentRepository;
import it.turin.myguido.repository.CoordinateRepository;
import it.turin.myguido.repository.PackageCostRepository;
import it.turin.myguido.repository.PackageRepository;
import it.turin.myguido.repository.TagRepository;
import it.turin.myguido.service.ApplicationService;
import it.turin.myguido.service.CityService;
import it.turin.myguido.service.CoordinateService;
import it.turin.myguido.service.MediaStorageServiceImpl;
import it.turin.myguido.service.UserService;

@RestController
@Validated
public class PackageController {
	@Autowired CityRepository cityRepository;
	@Autowired CityService cityService;
	@Autowired ApplicationService applicationService;
	@Autowired CoordinateService coordinateService;
	@Autowired UserService userService;
	@Autowired PackageCostRepository packageCostRepository;
	@Autowired PackageRepository packageRepository;
	@Autowired TagRepository tagRepository;
	@Autowired CoordinateRepository coordinateRepository;
	@Autowired CommentRepository commentRepository;
	@Autowired MediaStorageServiceImpl mediaStorageServiceImpl;
	
	@PostMapping(value = "private/create-package")
	@PreAuthorize("hasRole ('USER')")
	@Transactional(rollbackOn = Exception.class)
	public ResponseEntity<ApiResponseCustom> createPackage (
			@RequestBody @Valid CreatePackageRequest packageRequest,
		
			HttpServletRequest request
			) throws Exception {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		if(packageRepository.existsByPackageTitle(packageRequest.getPackageTitle())) {
			response.setMsg("Package title already taken");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		Date packCostStartDate = applicationService.adjustDate(new Date());
		Date packCostEndDate = applicationService.get9999Date();
		User user = userService.getAuthenticatedUser();
		Optional<City> city = cityRepository.findById(packageRequest.getCityId());
		if(!city.isPresent()) {
			response.setMsg("City not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}

		/*
		 * 
		 * -- Il prezzo di un package non può superare una certa cifra ? comunque da gestire lato front end
		 * --  
		 * */
		PackageCost packageCost = new PackageCost();
		packageCost.setPrice(packageRequest.getPackageCost());
		packageCost.setStartDate(packCostStartDate);
		packageCost.setEndDate(packCostEndDate);
		packageCost = packageCostRepository.save(packageCost);
		//To check if it works
		if(!(packageCost instanceof PackageCost)) {
			//Replace with custom exception
			throw new Exception("Package cost not saved");
		}
		Set<Coordinate> coordinates = coordinateService.savePackageCoordinates(packageRequest.getCoordinates());
		
		List<Tag> tagsRequest = tagRepository.findByTagIdInAndIsActiveTrue(packageRequest.getTags());
		Set<Tag> packageTags = new HashSet<Tag>(tagsRequest);
		
		Package pack = new Package();
		pack.setCity(city.get());
		pack.setPackageTitle(packageRequest.getPackageTitle());
		pack.setPackageDescription(packageRequest.getPackageDescription());
		pack.setActive(true);
		pack.setPackageOwner(user);
		pack.setPackageCost(packageCost);
		pack.setTags(packageTags);
		pack.setCoordinates(coordinates);
		packageRepository.save(pack);
		response.setMsg("Package created successfully");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}

	@GetMapping("private/get-package-by-owner") 
	@PreAuthorize("hasRole ('USER') ")
	public ResponseEntity<ApiResponseCustom> getPackage (
			@RequestParam @NotNull Long cityId,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Date today = applicationService.adjustDate(new Date());
		User packageOwner = userService.getAuthenticatedUser();
		Optional<City> city = cityRepository.findById(cityId);
		if(!city.isPresent()) {
			response.setMsg("City not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		List<PackageResponse> packages = packageRepository.getPackageResponse(packageOwner, today, city.get());
		if(packages.isEmpty()) {
			response.setMsg("You don't own a package at the moment");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		List<PackageCoordinateResponse> packageCoordinatesList = new ArrayList<>();
		packages.forEach(
				p -> {
					PackageCoordinateResponse pcResponse = new PackageCoordinateResponse();
					pcResponse.setPackageId(p.getPackageId());
					pcResponse.setPackageTitle(p.getPackageTitle());
					pcResponse.setPackageDescription(p.getPackageDescription());
					pcResponse.setRating(p.getRate());
					pcResponse.setCityName(p.getCityName());
					pcResponse.setPackageCost(p.getPackageCost());
					pcResponse.setCoordinates(coordinateRepository.getCoordinateResponse(p.getPackageId()));
					pcResponse.setTags(tagRepository.getTagResponse(p.getPackageId()));
					pcResponse.setComments(commentRepository.getCommentResponse(p.getPackageId()));
					packageCoordinatesList.add(pcResponse);
				}
				);
		response.setMsg(packageCoordinatesList);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}

//	TODO Get packages from customer/user
	@PostMapping("private/get-package-by-user")
	@PreAuthorize("hasRole ('USER') ")
	public ResponseEntity<ApiResponseCustom> getPackagesByUser (
			@RequestBody @Valid PackageRequest packageRequest,
			HttpServletRequest request
			){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Date today = applicationService.adjustDate(new Date());
		Optional<City> city = cityRepository.findById(packageRequest.getCityId());
		if(!city.isPresent()) {
			response.setMsg("City not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		List<Tag> tags = tagRepository.findByTagIdInAndIsActiveTrue(packageRequest.getTags());
		if(tags.isEmpty()) {
			response.setMsg("Tags not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		List<PackageResponse> packages = packageRepository.getPackageResponseByUser(today, city.get(), tags);
		if(packages.isEmpty()) {
			response.setMsg("No package found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		List<PackageCoordinateResponse> packageCoordinatesList = new ArrayList<>();
		packages.forEach(
				p -> {	
					PackageCoordinateResponse pcResponse = new PackageCoordinateResponse();
					pcResponse.setPackageId(p.getPackageId());
					pcResponse.setPackageTitle(p.getPackageTitle());
					pcResponse.setPackageDescription(p.getPackageDescription());
					pcResponse.setRating(p.getRate());
					pcResponse.setRatingCount(p.getRatingCount());
					pcResponse.setCityName(p.getCityName());
					pcResponse.setPackageCost(p.getPackageCost());
					pcResponse.setCoordinates(coordinateRepository.getCoordinateResponse(p.getPackageId()));
					pcResponse.setTags(tagRepository.getTagResponse(p.getPackageId()));
					pcResponse.setComments(commentRepository.getCommentResponse(p.getPackageId()));
					packageCoordinatesList.add(pcResponse);
				}
				);
		response.setMsg(packageCoordinatesList);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-package-bookmarked-by-user")
	@PreAuthorize("hasRole ('USER') ")
	public ResponseEntity<ApiResponseCustom> getPackageBookmarkedByUser (
			HttpServletRequest request) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		User user = userService.getAuthenticatedUser();
		Date today = applicationService.adjustDate(new Date());
		List<PackageResponse> packages = packageRepository.getPackageBookmarkedByUser(today, user);
		if(packages.isEmpty()) {
			response.setMsg("No packages saved at the moment");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		List<PackageCoordinateResponse> packageCoordinatesList = new ArrayList<>();
		packages.forEach(
				p -> {	
					PackageCoordinateResponse pcResponse = new PackageCoordinateResponse();
					pcResponse.setPackageId(p.getPackageId());
					pcResponse.setPackageTitle(p.getPackageTitle());
					pcResponse.setPackageDescription(p.getPackageDescription());
					pcResponse.setRating(p.getRate());
					pcResponse.setRatingCount(p.getRatingCount());
					pcResponse.setCityName(p.getCityName());
					pcResponse.setPackageCost(p.getPackageCost());
					pcResponse.setCoordinates(coordinateRepository.getCoordinateResponse(p.getPackageId()));
					pcResponse.setTags(tagRepository.getTagResponse(p.getPackageId()));
					pcResponse.setComments(commentRepository.getCommentResponse(p.getPackageId()));
					packageCoordinatesList.add(pcResponse);
				}
				);
		response.setMsg(packageCoordinatesList);
		response.setStatus(HttpStatus.OK);		
		return response.getResponseEntity();
	}
	
	
	//TODO integrate the possibility the update the tags in a package
	@PutMapping("private/update-package")
	@PreAuthorize("hasRole ('USER') ")
	@Transactional
	public ResponseEntity<ApiResponseCustom> updatePackage (
			@RequestBody @Valid UpdatePackageRequest updatePackageRequest,
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		boolean packageUpdated = false;
		Optional<Package> pack = packageRepository.findById(updatePackageRequest.getPackageId());
		if(!pack.isPresent()) {
			response.setMsg("Package not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		if(!pack.get().getPackageTitle().equals(updatePackageRequest.getPackageTitle())) {
			pack.get().setPackageTitle(updatePackageRequest.getPackageTitle());
			packageUpdated = true;
		}
		if(!pack.get().getPackageDescription().equals(updatePackageRequest.getPackageDescription())) {
			pack.get().setPackageDescription(updatePackageRequest.getPackageDescription());
			packageUpdated = true;
		}
		if(!pack.get().getPackageCost().getPrice().equals(updatePackageRequest.getPackageCost())) {
			Date startDate = applicationService.adjustDate(new Date());
			pack.get().getPackageCost().setEndDate(applicationService.adjustDate(startDate));
			Date endDate = applicationService.get9999Date();
			PackageCost packageCost = new PackageCost();
			packageCost.setStartDate(startDate);
			packageCost.setEndDate(endDate);
			packageCost.setPrice(updatePackageRequest.getPackageCost());
			packageCost = packageCostRepository.save(packageCost);
			pack.get().setPackageCost(packageCost);
			packageUpdated = true;

		}
		
		if (Boolean.TRUE.equals(updatePackageRequest.getCoordinatesChanged())) {
			Set<Coordinate> newCoordinates = new HashSet<>();
			for (UpdateCoordinateRequest uCoords : updatePackageRequest.getCoordinates()) {
				if(Boolean.FALSE.equals(uCoords.getNewCoordinate()) && Boolean.FALSE.equals(uCoords.getDelete()) && Boolean.FALSE.equals(uCoords.getUpdate())) {
					continue;
				}else if (Boolean.TRUE.equals(uCoords.getNewCoordinate())) {
					//Creare una nuova coordinata da inserire , e inserire nel pack
					Coordinate coordinate = new Coordinate();
					coordinate.setLatitude(uCoords.getLatitude());
					coordinate.setLongitude(uCoords.getLongitude());
					newCoordinates.add(coordinate);
				} else {
					for (Coordinate coords : pack.get().getCoordinates()) {
						if (uCoords.getCoordinateId().equals(coords.getCoordinateId())) {
							if (Boolean.TRUE.equals(uCoords.getDelete())) {
								coords.setValid(false);
							} else if (Boolean.TRUE.equals(uCoords.getUpdate())) {
								if (!uCoords.getLatitude().equals(coords.getLatitude())) {
									coords.setLatitude(uCoords.getLatitude());
								}
								if (!uCoords.getLongitude().equals(coords.getLongitude())) {
									coords.setLongitude(uCoords.getLongitude());
								}
							}

						}
					}
				}

			} 
			
			newCoordinates = coordinateService.saveCoordinateFromPackageUpdate(newCoordinates);
			pack.get().getCoordinates().addAll(newCoordinates);
			packageUpdated = true;
		}
		
		if (Boolean.TRUE.equals(updatePackageRequest.getTagsChanged())) {
			//TODO
		}
		if(packageUpdated) {
			response.setMsg("Package updated");
			response.setStatus(HttpStatus.OK);
			return response.getResponseEntity();
		}
		response.setMsg("You didn't update your package");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@DeleteMapping("private/delete-package")
	@PreAuthorize("hasRole ('USER')")
	@Transactional
	public ResponseEntity<ApiResponseCustom> deletePackage (
			@RequestParam @NotNull Long packageId,
			HttpServletRequest request) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Package> pack = packageRepository.findById(packageId);
		if(!pack.isPresent()) {
			response.setMsg("Package not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		pack.get().setPackageTitle("");
		pack.get().setActive(false);
		response.setMsg("Package cancelled");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/check-package-title")
	@PreAuthorize("hasRole ('USER')")
	public ResponseEntity<ApiResponseCustom> checkPackageTitle (
			@RequestParam @NotNull @NotBlank @NotEmpty String packageTitle,
			HttpServletRequest request) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		if(packageRepository.existsByPackageTitleIgnoreCase(packageTitle)) {
			response.setMsg(true);
			response.setStatus(HttpStatus.OK);
			return response.getResponseEntity();
		}
		response.setMsg(false);
		response.setStatus(HttpStatus.NOT_FOUND);
		return response.getResponseEntity();
	}
}
