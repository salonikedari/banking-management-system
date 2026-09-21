package com.jsp.banking.controller;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jsp.banking.dto.LoginRequest;
import com.jsp.banking.dto.RegisterRequest;
import com.jsp.banking.entity.User;
import com.jsp.banking.service.UserService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.jsp.banking.dto.LoginRequest;
import com.jsp.banking.security.JwtService;
import com.jsp.banking.entity.User;

import com.jsp.banking.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private UserService userService;
	
	private JwtService jwtService;

	public AuthController(UserService userService, JwtService jwtService) {
	    this.userService = userService;
	    this.jwtService = jwtService;
	}
	
	@PostMapping("/register")
	    public User registerUser(@RequestBody RegisterRequest request) {
	        return userService.registerUser(request);
	    }
	@PostMapping("/login")
	public String loginUser(@RequestBody LoginRequest request) {
	    return userService.loginUser(request);
	}

	
}
