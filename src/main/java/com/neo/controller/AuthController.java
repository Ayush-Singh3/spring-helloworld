package com.neo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    private static final Map<String, String> USER_STORE;

    static {
        Map<String, String> users = new HashMap<>();
        users.put("admin", "password");
        users.put("user", "secret");
        USER_STORE = Collections.unmodifiableMap(users);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null || !hasText(request.getUsername()) || !hasText(request.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new LoginResponse("Username and password must be provided."));
        }

        String expectedPassword = USER_STORE.get(request.getUsername());
        if (expectedPassword != null && expectedPassword.equals(request.getPassword())) {
            return ResponseEntity.ok(new LoginResponse("Login successful."));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new LoginResponse("Invalid credentials."));
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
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
        private String message;

        public LoginResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
