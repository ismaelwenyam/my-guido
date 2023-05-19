package it.turin.myguido.controller;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.turin.myguido.entity.City;
import it.turin.myguido.entity.Country;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.CityResponse;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.CityRepository;
import it.turin.myguido.repository.CountryRepository;
import it.turin.myguido.service.CityService;
import it.turin.myguido.service.CountryService;
import it.turin.myguido.service.UserService;

@RestController
@Validated
public class CityController {
	
	@Autowired CountryRepository countryRepository;
	@Autowired CityService cityService;
	@Autowired CountryService countryService;
	@Autowired UserService userService;
	@Autowired CityRepository cityRepository;
	
	@PostMapping("private/add-city")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponseCustom> addCity(@RequestParam @NotEmpty @NotBlank @NotNull String cityName,
			@RequestHeader (value = "User-Agent") String userAgent,
			@RequestParam @NotNull Long countryId,
			HttpServletRequest request){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		User user = userService.getAuthenticatedUser();
		String ipAddress = request.getRemoteAddr();
		
		Optional<Country> country = countryRepository.findById(countryId);
		if (!country.isPresent()) {
			response.setMsg("Country not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		if(cityRepository.existsByCityName(cityName)) {
			response.setMsg("City already present");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		cityRepository.save(new City(cityName, country.get()));
		response.setMsg("City saved");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-cities")
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getCities(
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request){
		
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		User user = userService.getAuthenticatedUser();
		String ipAddress = request.getRemoteAddr();

		List<CityResponse> cities = cityService.getCities();
		if (cities.isEmpty()) {
			response.setMsg("Cities not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		response.setMsg(cities);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-cities-by-country")
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getCitiesFromCountry(
			@RequestParam @NotNull Long countryId,
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		User user = userService.getAuthenticatedUser();
		String ipAddress = request.getRemoteAddr();
		
		Optional<Country> c = countryRepository.findById(countryId);
		if (!c.isPresent()) {
			response.setMsg("Country not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		List<CityResponse> cities = cityService.getCitiesFromCountry(c.get().getCountryName());
		if (cities.isEmpty()) {
			response.setMsg("Cities not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		response.setMsg(cities);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	//TODO Find cities by countryCode
	@GetMapping("private/get-cities-by-country-code")
	@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getCitiesByCountryCode(
			@RequestParam @NotNull String countryCode,
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		User user = userService.getAuthenticatedUser();
		String ipAddress = request.getRemoteAddr();
		
		Optional<Country> c = countryRepository.findByCountryCode(countryCode);
		if (!c.isPresent()) {
			response.setMsg("Country not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		
		List<CityResponse> cities = cityService.getCitiesFromCountry(c.get().getCountryName());
		if (cities.isEmpty()) {
			response.setMsg("Cities not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		response.setMsg(cities);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	//TODO Find cities by countryCode
		@GetMapping("private/get-city-by-name")
		@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
		public ResponseEntity<ApiResponseCustom> getCityByName(
				@RequestParam @NotNull String cityName,
				@RequestHeader (value = "User-Agent") String userAgent,
				HttpServletRequest request){
			ResponseEntityHandler response = new ResponseEntityHandler(request);
			
			User user = userService.getAuthenticatedUser();
			String ipAddress = request.getRemoteAddr();
			
			Optional<CityResponse> city = cityRepository.getCityByName(cityName);
			if (city.isEmpty()) {
				response.setMsg("Cities not found");
				response.setStatus(HttpStatus.NOT_FOUND);
				return response.getResponseEntity();
			}
			response.setMsg(city.get());
			response.setStatus(HttpStatus.OK);
			return response.getResponseEntity();
		}
	
}
