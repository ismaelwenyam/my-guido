package it.turin.myguido.security;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import it.turin.myguido.entity.Authority;
import it.turin.myguido.entity.User;


public final class JwtUserFactory {

	private JwtUserFactory() {
	}

	public static JwtUser create(User user) {
		
		return new JwtUser(
				user.getUserName(),
				user.getPassword(),
				mapToGrantedAuthorities(user.getAuthorities()),
				user.getEnabled()
				);
	}

	private static List<GrantedAuthority> mapToGrantedAuthorities(Set<Authority> authorities) {
		return authorities.stream()
				.map(authority -> new SimpleGrantedAuthority(authority.getAuthorityName().name()))
				.collect(Collectors.toList());
	}
}
