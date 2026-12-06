
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ================= BASIC USER QUERIES =================

    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    Optional<User> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    Optional<User> findByUserId(Long userId);

    Optional<User> findByUserIdAndRole(Long userId, Role role);

    List<User> findAllByRole(Role role);

    boolean existsByRole(Role role);

    // ================= COUNT QUERIES =================

    long countByRole(Role role);

    long countByAccountStatus(AccountStatus accountStatus);

    long countByRoleAndAccountStatus(
            Role role,
            AccountStatus accountStatus
    );

    // ================= CUSTOMER / USER SEARCH =================

    @Query("""
            SELECT u FROM User u
            WHERE u.role = :role
            AND (:status IS NULL OR u.accountStatus = :status)
            AND (
                :keyword IS NULL
                OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR u.phone LIKE CONCAT('%', :keyword, '%')
            )
            """)
    Page<User> searchUsers(
            @Param("role") Role role,
            @Param("status") AccountStatus status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // ================= WORKER SEARCH =================

    @Query(
            value = """
                    SELECT u FROM User u
                    LEFT JOIN WorkerProfile wp ON wp.user = u
                    WHERE u.role = :role
                    AND (:status IS NULL OR u.accountStatus = :status)
                    AND (:identityStatus IS NULL
                         OR wp.identityVerificationStatus = :identityStatus)
                    AND (:skillStatus IS NULL
                         OR wp.skillVerificationStatus = :skillStatus)
                    AND (
                        :keyword IS NULL
                        OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR u.phone LIKE CONCAT('%', :keyword, '%')
                        OR LOWER(COALESCE(wp.profession, ''))
                           LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(COALESCE(wp.specialization, ''))
                           LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                    """,
            countQuery = """
                    SELECT COUNT(u) FROM User u
                    LEFT JOIN WorkerProfile wp ON wp.user = u
                    WHERE u.role = :role
                    AND (:status IS NULL OR u.accountStatus = :status)
                    AND (:identityStatus IS NULL
                         OR wp.identityVerificationStatus = :identityStatus)
                    AND (:skillStatus IS NULL
                         OR wp.skillVerificationStatus = :skillStatus)
                    AND (
                        :keyword IS NULL
                        OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR u.phone LIKE CONCAT('%', :keyword, '%')
                        OR LOWER(COALESCE(wp.profession, ''))
                           LIKE LOWER(CONCAT('%', :keyword, '%'))
                        OR LOWER(COALESCE(wp.specialization, ''))
                           LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                    """
    )
    Page<User> searchWorkers(
            @Param("role") Role role,
            @Param("status") AccountStatus status,
            @Param("identityStatus") IdentityVerificationStatus identityStatus,
            @Param("skillStatus") SkillVerificationStatus skillStatus,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
