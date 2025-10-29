package com.faisalali.ecommerce.repository;

import com.faisalali.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ 1️⃣ — Find user by email (for login or forgot-password)
    Optional<User> findByEmail(String email);

    // ✅ 2️⃣ — Find active user by email (ignore deleted/disabled accounts)
    Optional<User> findByEmailAndActiveTrue(String email);
    Optional<User> findByEmailAndMobile(String email, String mobile);

    // ✅ Single call to check if user exists with same email or mobile
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email OR u.mobile = :mobile")
    boolean existsByEmailOrMobile(String email, String mobile);

    // (Optional) If you want to fetch user instead of just checking existence:
    @Query("SELECT u FROM User u WHERE u.email = :email OR u.mobile = :mobile")
    Optional<User> findByEmailOrMobile(String email, String mobile);
    // ✅ 3️⃣ — Find user by mobile number
    Optional<User> findByMobile(String mobile);

    // ✅ 4️⃣ — Check duplicate email (useful during registration)
    boolean existsByEmail(String email);

    // ✅ 5️⃣ — Check duplicate mobile number
    boolean existsByMobile(String mobile);

    // ✅ 6️⃣ — Get all active users
    List<User> findAllByActiveTrue();

    // ✅ 7️⃣ — Get users by role (e.g., ADMIN / CUSTOMER)
    List<User> findByRole(String role);

    // ✅ 8️⃣ — Find active users by role
    List<User> findByRoleAndActiveTrue(String role);
    // ✅ 🔟 — Custom query: get recently registered users
    @Query("SELECT u FROM User u WHERE u.active = true ORDER BY u.createdAt DESC")
    List<User> findRecentActiveUsers();

    // ✅ 1️⃣1️⃣ — Count users by role
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(String role);

    // ✅ 1️⃣2️⃣ — Native query: get users registered in the last X days
    @Query(value = "SELECT * FROM users WHERE created_at >= NOW() - INTERVAL ?1 DAY", nativeQuery = true)
    List<User> findUsersRegisteredInLastNDays(int days);
}
