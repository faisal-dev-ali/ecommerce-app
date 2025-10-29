package com.faisalali.ecommerce.service.impl;

import com.faisalali.ecommerce.dto.AuthResponse;
import com.faisalali.ecommerce.dto.ForgotPasswordRequest;
import com.faisalali.ecommerce.dto.ResetPasswordRequest;
import com.faisalali.ecommerce.dto.UserDTO;
import com.faisalali.ecommerce.entity.User;
import com.faisalali.ecommerce.exception.*;
import com.faisalali.ecommerce.mapper.UserMapper;
import com.faisalali.ecommerce.repository.UserRepository;
import com.faisalali.ecommerce.service.UserService;
import com.faisalali.ecommerce.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final ObjectMapper objectMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public UserDTO register(UserDTO request) {
        log.info("Attempting to register user with email: {} and mobile: {}", request.getEmail(), request.getMobile());

        // Validate if user already exists
        validateDuplicateUser(request);

        // Convert DTO → Entity and hash password
        User user = UserMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Save to DB
        User savedUser = userRepository.save(user);

        log.info("User registered successfully with ID: {}", savedUser.getId());
        return UserMapper.toDTO(savedUser);
    }

    private void validateDuplicateUser(UserDTO request) {
        if (userRepository.existsByEmailOrMobile(request.getEmail(), request.getMobile())) {
            throw new DuplicateResourceException("User already exists with same Email or Mobile");
        }
    }


    @Override
    public AuthResponse login(UserDTO request) {
        log.info("Login attempt for email: {}", request.getEmail());

        // 1️⃣ Fetch user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with given email"));

        // 2️⃣ Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .authenticated(true)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(LocalDateTime.now().plusMinutes(15))
                .refreshTokenExpiry(LocalDateTime.now().plusDays(7))
                .user(UserMapper.toDTO(user))
                .statusCode("S002")
                .message("Login successful")
                .build();
    }



    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        String email = jwtTokenProvider.extractEmail(refreshToken);
        String newAccessToken = jwtTokenProvider.generateAccessToken(email, Map.of("role", "USER"));

        return AuthResponse.builder()
                .authenticated(true)
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .message("Access token refreshed successfully")
                .statusCode("S002")
                .build();
    }

    @Override
    public UserDTO getCurrentUser(String email) {
        return null;
    }

    @Override
    public UserDTO getUserById(Long userId) {
        return null;
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return List.of();
    }

    @Override
    public UserDTO updateProfile(Long userId, UserDTO request) {
        return null;
    }

    @Override
    public void changePassword(ResetPasswordRequest request) {

    }

    @Override
    public void forgotPassword(String email) {

    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {

    }

    @Override
    public void logout(String email) {

    }

    @Override
    public void deactivateAccount(Long userId) {

    }

    @Override
    public boolean verifyEmail(String verificationToken) {
        return false;
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {

    }

    private String objectToJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            return "{}";
        }
    }
}
