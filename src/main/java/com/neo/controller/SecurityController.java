package com.neo.controller;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.neo.service.SecurityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/security")
public class SecurityController {

    private final SecurityService securityService;

    public SecurityController(SecurityService securityService) {
        this.securityService = securityService;
    }

    @GetMapping("/status")
    public ResponseEntity<SecurityStatusResponse> status() {
        SecurityStatusResponse payload = new SecurityStatusResponse("UP", securityService.getAlgorithm());
        return ResponseEntity.ok(payload);
    }

    @PostMapping("/hash")
    public ResponseEntity<PasswordHashResponse> hash(@RequestBody PasswordHashRequest request) {
        if (request == null || !StringUtils.hasText(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not be empty");
        }
        String encodedPassword = securityService.hashPassword(request.getPassword());
        PasswordHashResponse payload = new PasswordHashResponse(encodedPassword, securityService.getAlgorithm());
        return ResponseEntity.ok(payload);
    }

    @PostMapping("/verify")
    public ResponseEntity<PasswordVerifyResponse> verify(@RequestBody PasswordVerifyRequest request) {
        if (request == null || !StringUtils.hasText(request.getPassword()) || !StringUtils.hasText(request.getHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password and hash must not be empty");
        }

        boolean valid = securityService.verifyPassword(request.getPassword(), request.getHash());
        PasswordVerifyResponse payload = new PasswordVerifyResponse(valid);
        return ResponseEntity.ok(payload);
    }

    public static class PasswordHashRequest {
        private final String password;

        @JsonCreator
        public PasswordHashRequest(@JsonProperty("password") String password) {
            this.password = password;
        }

        public String getPassword() {
            return password;
        }
    }

    public static class PasswordVerifyRequest {
        private final String password;
        private final String hash;

        @JsonCreator
        public PasswordVerifyRequest(@JsonProperty("password") String password,
                                     @JsonProperty("hash") String hash) {
            this.password = password;
            this.hash = hash;
        }

        public String getPassword() {
            return password;
        }

        public String getHash() {
            return hash;
        }
    }

    public static class SecurityStatusResponse {
        private final String status;
        private final String algorithm;

        public SecurityStatusResponse(String status, String algorithm) {
            this.status = status;
            this.algorithm = algorithm;
        }

        public String getStatus() {
            return status;
        }

        public String getAlgorithm() {
            return algorithm;
        }
    }

    public static class PasswordHashResponse {
        private final String hash;
        private final String algorithm;

        public PasswordHashResponse(String hash, String algorithm) {
            this.hash = hash;
            this.algorithm = algorithm;
        }

        public String getHash() {
            return hash;
        }

        public String getAlgorithm() {
            return algorithm;
        }
    }

    public static class PasswordVerifyResponse {
        private final boolean valid;

        public PasswordVerifyResponse(boolean valid) {
            this.valid = valid;
        }

        public boolean isValid() {
            return valid;
        }
    }
}
