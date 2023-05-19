package it.turin.myguido.service;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import it.turin.myguido.entity.Authority;
import it.turin.myguido.entity.AuthorityName;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.request.SignUpRequest;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.AuthorityRepository;
import it.turin.myguido.repository.UserRepository;


@Service
public class UserService {

	@Autowired UserRepository userRepository;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired AuthorityRepository authorityRepository;


	public User getAuthenticatedUser() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		List<String> auts = authentication.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toList());

		if(!auts.contains("ROLE_ANONYMOUS")) {
			User u = userRepository.findByUserName(authentication.getName()).get();
			return u;
		}else {
			return null;
		}

	}


	public byte[] getSHA(String input) throws NoSuchAlgorithmException {	
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		return md.digest(input.getBytes(StandardCharsets.UTF_8));
	} 


	public String toHexString(byte[] hash) {

		BigInteger number = new BigInteger(1, hash);
		StringBuilder hexString = new StringBuilder(number.toString(16));

		while (hexString.length() < 32) {
			hexString.insert(0, '0');
		}

		return hexString.toString().toUpperCase();

	}

	public void setAuthority(long countUsers, User user) {
		Optional<Authority> userAuthority = Optional.empty();

			if(countUsers > 0) {
				userAuthority = authorityRepository.findByAuthorityName(AuthorityName.ROLE_USER);

			} else {
				userAuthority = authorityRepository.findByAuthorityName(AuthorityName.ROLE_ADMIN);
			}
	

		user.setAuthorities(Collections.singleton(userAuthority.get()));
	}

	


	public boolean compareTwoUser(ResponseEntityHandler response, User user1, User user2) {
		if(user1 == user2) {
			response.setMsg("Can't add reaction to your own comment");
			response.setStatus(HttpStatus.BAD_REQUEST);
			return true;
		}

		return false;
	}


	public User addUser(SignUpRequest signUpRequest) {

		long userCount = userRepository.count();
		User user = new User(signUpRequest.getEmail(), signUpRequest.getUsername());
		user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
		User u = userRepository.save(user);
		setAuthority(userCount, user);

		return u;
	}
	
	

}

