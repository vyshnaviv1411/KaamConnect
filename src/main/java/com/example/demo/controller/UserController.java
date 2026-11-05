
package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.RegisterResponse;
import com.example.demo.dto.UserProfileResponse;
import com.example.demo.dto.UserProfileUpdateRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.service.JwtService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
@Validated
public class UserController {

	private final UserService userService;
	private final JwtService jwtService;

	public UserController(UserService userService,
	                      JwtService jwtService) {
	    this.userService = userService;
	    this.jwtService = jwtService;
	}

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        try {

            Role role = Role.valueOf(
                    request.getRole().trim().toUpperCase()
            );

            // Admin registration is not allowed publicly
            if (role == Role.ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Admin registration is not allowed");
            }

            User user = new User();

            user.setFullName(request.getFullName().trim());
            user.setEmail(request.getEmail().trim().toLowerCase());
            user.setPhone(request.getPhone().trim());
            user.setPassword(request.getPassword());
            user.setRole(role);

            User savedUser = userService.registerUser(user);

            RegisterResponse response = new RegisterResponse(
                    savedUser.getUserId(),
                    savedUser.getFullName(),
                    savedUser.getEmail(),
                    savedUser.getPhone(),
                    savedUser.getRole(),
                    savedUser.getAccountStatus()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body("Invalid role. Choose CUSTOMER or WORKER.");

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
    


@PostMapping("/login")
public ResponseEntity<?> loginUser(
        @Valid @RequestBody LoginRequest request) {

    try {

        User user = userService.authenticateUser(
                request.getEmail().trim().toLowerCase(),
                request.getPassword()
        );

        // Generate JWT token
        String token = jwtService.generateToken(user);

        LoginResponse response = new LoginResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Login successful",
                token
        );

        return ResponseEntity.ok(response);

    } catch (RuntimeException e) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(e.getMessage());
    }
}

@GetMapping("/test/protected")
public ResponseEntity<String> testProtectedEndpoint(
        Authentication authentication) {

    return ResponseEntity.ok(
            "Welcome " + authentication.getName()
                    + "! JWT authentication successful."
    );
}


@GetMapping("/me")
public ResponseEntity<UserProfileResponse> getMyProfile(
        Authentication authentication) {

    User user = userService.getUserByEmail(
        authentication.getName()
    ).orElseThrow(() ->
        new RuntimeException("User not found")
    );

    UserProfileResponse response = new UserProfileResponse(
        user.getUserId(),
        user.getFullName(),
        user.getEmail(),
        user.getPhone(),
        user.getRole(),
        user.getAccountStatus()
    );

    return ResponseEntity.ok(response);
}


@PutMapping("/me")
public ResponseEntity<UserProfileResponse> updateMyProfile(
        Authentication authentication,
        @Valid @RequestBody UserProfileUpdateRequest request) {

    User user = userService.getUserByEmail(
        authentication.getName()
    ).orElseThrow(() ->
        new RuntimeException("User not found")
    );

    User updatedUser = userService.updateUserProfile(
        user.getUserId(),
        request.getFullName(),
        request.getPhone()
    );

    UserProfileResponse response = new UserProfileResponse(
        updatedUser.getUserId(),
        updatedUser.getFullName(),
        updatedUser.getEmail(),
        updatedUser.getPhone(),
        updatedUser.getRole(),
        updatedUser.getAccountStatus()
    );

    return ResponseEntity.ok(response);
}


}
