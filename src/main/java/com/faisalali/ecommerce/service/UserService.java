package com.faisalali.ecommerce.service;

import com.faisalali.ecommerce.dto.*;

import java.util.List;

public interface UserService {

    // ✅ 1️⃣ Register new user
    UserDTO register(UserDTO request);

    // ✅ 2️⃣ User login (returns JWT access & refresh tokens)
    AuthResponse login(UserDTO request);

    // ✅ 3️⃣ Refresh access token using refresh token
    AuthResponse refreshToken(String refreshToken);

    // ✅ 4️⃣ Get currently logged-in user profile
    UserDTO getCurrentUser(String email);

    // ✅ 5️⃣ Get user by ID (admin only)
    UserDTO getUserById(Long userId);

    // ✅ 6️⃣ Get all users (admin only)
    List<UserDTO> getAllUsers();

    // ✅ 7️⃣ Update user profile
    UserDTO updateProfile(Long userId, UserDTO request);

    // ✅ 8️⃣ Change password (old → new)
    void changePassword(ResetPasswordRequest request);

    // ✅ 9️⃣ Forgot password → send reset email/token
    void forgotPassword(String email);

    // ✅ 🔟 Reset password using token
    void resetPassword(ResetPasswordRequest request);

    // ✅ 11️⃣ Logout (invalidate refresh token)
    void logout(String email);

    // ✅ 12️⃣ Delete or deactivate user account
    void deactivateAccount(Long userId);

    // ✅ 13️⃣ Verify email (after registration)
    boolean verifyEmail(String verificationToken);

    // ✅ Forgot password — send email with reset link
    void forgotPassword(ForgotPasswordRequest request);
}
