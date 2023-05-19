package it.turin.myguido.security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import it.turin.myguido.entity.User;
import it.turin.myguido.repository.UserRepository;


@Service
public class JwtUserDetailsServiceImpl implements UserDetailsService{

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
		Optional<User> user = userRepository.findByUserNameOrUserEmail(usernameOrEmail,usernameOrEmail);

		if (!user.isPresent()) {
			throw new UsernameNotFoundException(String.format("No user found with username '%s'.", usernameOrEmail));
		} else {
			return JwtUserFactory.create(user.get());
		}
	}
}

	

