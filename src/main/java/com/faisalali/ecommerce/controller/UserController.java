package com.faisalali.ecommerce.controller;

import com.faisalali.ecommerce.dto.AuthResponse;
import com.faisalali.ecommerce.dto.ServiceResponse;
import com.faisalali.ecommerce.dto.UserDTO;
import com.faisalali.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/user/")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ServiceResponse<UserDTO>> registerUser(@Valid @RequestBody UserDTO userDTO) {

        log.info("🔹 Registering new user with email: {}", userDTO.getEmail());

        UserDTO registeredUser = userService.register(userDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ServiceResponse.<UserDTO>builder()
                        .status(true)
                        .statusCode("S001")
                        .message("User registered successfully")
                        .data(registeredUser)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return access & refresh tokens")
    public ResponseEntity<ServiceResponse<AuthResponse>> login(@Valid @RequestBody UserDTO userDTO) {
        AuthResponse response = userService.login(userDTO);
        return ResponseEntity.ok(ServiceResponse.<AuthResponse>builder()
                .status(true)
                .statusCode(response.getStatusCode())
                .message(response.getMessage())
                .data(response)
                .build());
    }

    @GetMapping("refresh-token")
    public ResponseEntity<ServiceResponse<?>> refreshToken(@RequestParam String refreshToken) {
        AuthResponse response = userService.refreshToken(refreshToken);

        return ResponseEntity.ok(ServiceResponse.success("S002", "Token refreshed successfully", response));
    }

}
