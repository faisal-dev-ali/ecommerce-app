package com.faisalali.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean authenticated;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime accessTokenExpiry;
    private LocalDateTime refreshTokenExpiry;
    private UserDTO user;
    private String message;
    private String statusCode;

    // ✅ Optional convenience static methods
    public static AuthResponse success(UserDTO user, String accessToken, String refreshToken,
                                       LocalDateTime accessExpiry, LocalDateTime refreshExpiry) {
        return AuthResponse.builder()
                .authenticated(true)
                .user(user)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(accessExpiry)
                .refreshTokenExpiry(refreshExpiry)
                .message("Login successful")
                .statusCode("S001")
                .build();
    }

    public static AuthResponse failure(String message, String code) {
        return AuthResponse.builder()
                .authenticated(false)
                .message(message)
                .statusCode(code)
                .build();
    }
}


