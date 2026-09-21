package com.jsp.banking.service;

import org.springframework.stereotype.Service;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.jsp.banking.dto.LoginRequest;
import com.jsp.banking.dto.RegisterRequest;
import com.jsp.banking.entity.User;
import com.jsp.banking.repo.UserRepo;
import com.jsp.banking.security.JwtService;

@Service
public class UserService {
	private UserService userService;
	private JwtService jwtService;
	

	private UserRepo userrepo;
	private PasswordEncoder passwordEncoder;

	public UserService(UserRepo userrepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

this.userrepo = userrepo;
this.passwordEncoder = passwordEncoder;
this.jwtService = jwtService;
}
	public User registerUser(RegisterRequest request) {
		if (userrepo.findByEmail(request.getEmail()) != null) {
		    throw new RuntimeException("Email already registered");
		}

	        User user = new User();

	        user.setName(request.getName());
	        user.setEmail(request.getEmail());
	        user.setPassword(passwordEncoder.encode(request.getPassword()));

	        return userrepo.save(user);
	    }
	public String loginUser(LoginRequest request) {

	    User user = userrepo.findByEmail(request.getEmail());

	    if (user != null &&
	            passwordEncoder.matches(
	                    request.getPassword(),
	                    user.getPassword())) {

	        return jwtService.generateToken(user.getEmail());
	    }

	    return "Invalid email or password";
	}
	
	public boolean checkPassword(String rawPassword, String encodedPassword) {
	    return passwordEncoder.matches(rawPassword, encodedPassword);
	}
	public User findByEmail(String email) {
	    User user = userrepo.findByEmail(email);

	    if (user == null) {
	        throw new RuntimeException("Invalid email or password");
	    }

	    return user;
	}
	
}
