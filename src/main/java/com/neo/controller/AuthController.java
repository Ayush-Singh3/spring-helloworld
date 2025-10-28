package com.neo.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
		validateRequest(request);

		if (!authenticate(request)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		}

		LoginResponse response = new LoginResponse(UUID.randomUUID().toString(), "Login successful");
		return ResponseEntity.ok(response);
	}

	private void validateRequest(LoginRequest request) {
		if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required");
		}
	}

	private boolean authenticate(LoginRequest request) {
		return "admin".equals(request.getUsername()) && "password".equals(request.getPassword());
	}

	public static class LoginRequest {
		private String username;
		private String password;

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}
	}

	public static class LoginResponse {
		private String token;
		private String message;

		public LoginResponse(String token, String message) {
			this.token = token;
			this.message = message;
		}

		public String getToken() {
			return token;
		}

		public String getMessage() {
			return message;
		}
	}
}
