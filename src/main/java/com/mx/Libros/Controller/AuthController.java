package com.mx.Libros.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.Libros.Dto.LoginRequest;
import com.mx.Libros.Entity.LoginResponse;
import com.mx.Libros.Service.JwtService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api")
public class AuthController {
	
		@Autowired
	    private AuthenticationManager authenticationManager;

	    @Autowired
	    private UserDetailsService userDetailsService;

	    @Autowired
	    private JwtService jwtService;

	    @GetMapping("/login")
	    public ResponseEntity<LoginResponse> login(@RequestParam String username, @RequestParam String password) {
	        try {
	            // Autenticar usuario
	            authenticationManager.authenticate(
	                new UsernamePasswordAuthenticationToken(username, password)
	            );
	            
	            // Generar JWT
	            final UserDetails userDetails = userDetailsService.loadUserByUsername(username);
	            final String jwt = jwtService.generateToken(userDetails);
	            
	            return ResponseEntity.ok(new LoginResponse(jwt));
	        } catch (Exception e) {
	            return ResponseEntity.badRequest().build();
	        }
	    }

}
