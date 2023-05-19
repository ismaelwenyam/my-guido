package it.turin.myguido.controller;

import java.io.IOException;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;

import it.turin.myguido.entity.Media;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.request.SignInRequest;
import it.turin.myguido.payload.request.SignUpRequest;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.MediaRepository;
import it.turin.myguido.repository.UserRepository;
import it.turin.myguido.security.JwtAuthenticationResponse;
import it.turin.myguido.security.JwtTokenUtil;
import it.turin.myguido.service.MediaStorageServiceImpl;
import it.turin.myguido.service.UserService;

@RestController
public class UserController {
	
	@Autowired JwtTokenUtil jwtTokenUtil;
	@Autowired AuthenticationManager authenticationManager;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired UserDetailsService userDetailsService;
	@Autowired UserRepository userRepository;
	@Autowired UserService userService;
	@Autowired MediaStorageServiceImpl mediaStorageServiceImpl;
	@Autowired MediaRepository mediaRepository;
	
	@Value("${jwt.header}")
	private String tokenHeader;
	
	@PostMapping("public/signup")
	@Transactional
	public ResponseEntity<ApiResponseCustom> signUp(
			@RequestParam @NotEmpty @NotNull @NotBlank String email,
			@RequestParam @NotEmpty @NotNull @NotBlank String username,
			@RequestParam @NotEmpty @NotNull @NotBlank String password,
			@RequestParam (required = false) MultipartFile file,
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request) throws IOException{
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		String ipAddress = request.getRemoteAddr();
		
		long userCount = userRepository.count();
		SignUpRequest signUpRequest = new SignUpRequest(email, username, password);
		
		if (userRepository.existsByUserEmail(signUpRequest.getEmail())) {
			response.setMsg("Your mail is already registered");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}else if (userRepository.existsByUserName(signUpRequest.getUsername())) {
			response.setMsg("Username already taken");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		
		User user = userService.addUser(signUpRequest);
		if (!(user instanceof User)) {
			response.setMsg("Couldn't save user");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return response.getResponseEntity();
		}
		mediaStorageServiceImpl.saveMedia(file, username);
		String extension = FilenameUtils.getExtension(file.getOriginalFilename());
		Media media = new Media();
		media.setFileName(username);
		media.setFileExtention(extension);
		mediaRepository.save(media);
		
		response.setMsg("User successfully registered. Please Sign in now! ");
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@PostMapping("public/signin")
	public ResponseEntity<ApiResponseCustom> signIn(@RequestBody @Valid SignInRequest signInRequest,
			@RequestHeader (value = "User-Agent") String userAgent,
			HttpServletRequest request,HttpServletResponse response) throws AuthenticationException, JsonProcessingException{
		ResponseEntityHandler responseEntity = new ResponseEntityHandler(request);
		String ipAddress = request.getRemoteAddr();
		Optional<User> user = userRepository.findByUserNameOrUserEmail(signInRequest.getUsernameOrEmail(),signInRequest.getUsernameOrEmail());
		if (!user.isPresent()) {
			responseEntity.setMsg("Please sign up and try again");
			responseEntity.setStatus(HttpStatus.BAD_REQUEST);
			return responseEntity.getResponseEntity();
		}

		final Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(user.get().getUserName(), signInRequest.getPassword()));

		SecurityContextHolder.getContext().setAuthentication(authentication);	
		final UserDetails userDetails = userDetailsService.loadUserByUsername(user.get().getUserName());
		final String token = jwtTokenUtil.generateToken(userDetails);
		
		
		response.setHeader(tokenHeader, token);
		responseEntity.setMsg(new JwtAuthenticationResponse(userDetails.getUsername(), userDetails.getAuthorities(), token));
		responseEntity.setStatus(HttpStatus.OK);
		return responseEntity.getResponseEntity();
	}
	
	@GetMapping()
	@PreAuthorize("hasRole ('USER')")
	public ResponseEntity<ApiResponseCustom> searchCreator (
			
			HttpServletRequest request
			) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		
		
		//TODO
		
		
		return response.getResponseEntity();
	}
}
