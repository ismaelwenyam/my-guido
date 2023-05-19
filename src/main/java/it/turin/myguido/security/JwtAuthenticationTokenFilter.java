package it.turin.myguido.security;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationTokenFilter extends OncePerRequestFilter{

	
	@Value("${jwt.header}")
	private String tokenHeader;
	
//	@Autowired LogoutTrace logoutTrace;
	
	@Autowired
    private JwtTokenUtil jwtTokenUtil;
	
	  @Override
	    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
	        
	    	//String xString = request.getHeader("User-Agent");
	    	
	    	String authToken = request.getHeader(this.tokenHeader);
	    	
	    	
	    	//CONTROLLO SU LOGOUT TRACE TABLE
	    	
//	    	Optional<LogoutTrace> logoutTrace = logoutTraceRepository.findByTokenNotValid(authToken);
//	    	
//	    	if (logoutTrace.isPresent()) {
//	    		
//					authToken = null;
//				
//			}

	        UserDetails userDetails = null;

	        if(authToken != null){
	            userDetails = jwtTokenUtil.getUserDetails(authToken);
	        }

	        // ctrl if user is banned. The ctrl doesen't start if the call is 'public'
//	        if(authToken != null && userDetails != null){
//		        if(!userRepository.findByUsername(userDetails.getUsername()).get().getEnabled()) {
//		        	userDetails = null;
//				}
//	        }
	        
	        
	        if (userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {

	            // controllo integrita' token
	            if (jwtTokenUtil.validateToken(authToken, userDetails)) {
	                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	                SecurityContextHolder.getContext().setAuthentication(authentication);
	            }
	        }

	        chain.doFilter(request, response);
	    }

}
