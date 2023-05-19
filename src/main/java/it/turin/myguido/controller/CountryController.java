package it.turin.myguido.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.Length;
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

import it.turin.myguido.entity.Country;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.CountryRepository;
import it.turin.myguido.service.CountryService;
import it.turin.myguido.service.UserService;


@RestController
@Validated
public class CountryController {
	
	@Autowired CountryService countryService;
	@Autowired UserService userService;
	@Autowired CountryRepository countryRepository;
	
	@PostMapping("private/add-country")
	@PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
	public ResponseEntity<ApiResponseCustom> addCountry(
			@RequestParam @NotBlank @NotEmpty @NotNull String countryName,
			@RequestParam @NotBlank @NotEmpty @NotNull @Length(min = 2,max = 2) String countryCode,
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		String ipAddress = request.getRemoteAddr();
		
		if(countryRepository.existsByCountryName(countryName)) {
			response.setMsg("Country already inserted");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		
		Country country = new Country(countryName.toUpperCase(), countryCode.toUpperCase());
		countryRepository.save(country);
		response.setMsg("Country inserted");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-countries")
	@PreAuthorize("hasRole('USER') or hasRole('SUPERADMIN') or hasRole('ADMIN')")
	public ResponseEntity<ApiResponseCustom> getCountries(
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request){
		
		User user = userService.getAuthenticatedUser();
		String ipAddress = request.getRemoteAddr();
		
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		List<Country> countries = countryService.getAllCountries(); 
		if (countries.isEmpty()) {
			response.setMsg("Countries not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		response.setMsg(countries);
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	

}
