
package com.example.demo.serviceimpl;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.PreferredLanguage;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;

import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;

import com.example.demo.service.UserService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerProfileRepository customerProfileRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final NotificationEventPublisher notificationEvents;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CustomerProfileRepository customerProfileRepository,
            WorkerProfileRepository workerProfileRepository,
            NotificationEventPublisher notificationEvents) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.customerProfileRepository = customerProfileRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.notificationEvents = notificationEvents;
    }

    // --------------------------------------------------
    // 1. REGISTER USER
    // --------------------------------------------------

    @Override
    @Transactional
    public User registerUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User details are required.");
        }

        if (user.getRole() == null) {
            throw new IllegalArgumentException("User role is required.");
        }

        // ADMIN accounts can only be created through secure bootstrap
        // or a separately authorized administrative process.
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Public administrator registration is not allowed."
            );
        }

        if (user.getRole() != Role.CUSTOMER
                && user.getRole() != Role.WORKER) {
            throw new IllegalArgumentException("Invalid registration role.");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()
                || user.getPhone() == null || user.getPhone().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Email, phone and password are required."
            );
        }

        String email = user.getEmail().trim().toLowerCase();
        String phone = user.getPhone().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        if (userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException(
                    "Phone number is already registered."
            );
        }

        user.setEmail(email);
        user.setPhone(phone);
        user.setFullName(user.getFullName().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.CUSTOMER) {

            CustomerProfile profile = new CustomerProfile();
            profile.setUser(savedUser);
            profile.setPreferredLanguage(PreferredLanguage.ENGLISH);

            customerProfileRepository.save(profile);
        }

        if (savedUser.getRole() == Role.WORKER) {

            WorkerProfile workerProfile = new WorkerProfile();
            workerProfile.setUser(savedUser);

            workerProfileRepository.save(workerProfile);
        }

        for (User admin : userRepository.findAllByRole(Role.ADMIN)) {
            notificationEvents.publish(
                    admin.getUserId(),
                    "New " + savedUser.getRole().name().toLowerCase()
                            + " registration",
                    savedUser.getFullName() + " registered as a "
                            + savedUser.getRole().name().toLowerCase() + ".",
                    NotificationType.ACCOUNT,
                    "USER",
                    savedUser.getUserId(),
                    "user:" + savedUser.getUserId()
                            + ":registered:admin:" + admin.getUserId());
        }

        return savedUser;
    }

    // --------------------------------------------------
    // 2. GET USER BY EMAIL
    // --------------------------------------------------

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // --------------------------------------------------
    // 3. GET USER BY PHONE
    // --------------------------------------------------

    @Override
    public Optional<User> getUserByPhone(String phone) {
        return userRepository.findByPhone(phone);
    }

    // --------------------------------------------------
    // 4. CHECK EMAIL
    // --------------------------------------------------

    @Override
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    // --------------------------------------------------
    // 5. CHECK PHONE
    // --------------------------------------------------

    @Override
    public boolean phoneExists(String phone) {
        return userRepository.existsByPhone(phone);
    }

    // --------------------------------------------------
    // 6. AUTHENTICATE USER
    // --------------------------------------------------

    @Override
    public User authenticateUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password.")
                );

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Your account is not active.");
        }

        return user;
    }

    // --------------------------------------------------
    // 7. GET USER BY ID
    // --------------------------------------------------

    @Override
    public User getUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found.")
                );
    }

    // --------------------------------------------------
    // 8. UPDATE USER PROFILE
    // --------------------------------------------------

    @Override
    @Transactional
    public User updateUserProfile(
            Long userId,
            String fullName,
            String phone) {

        User user = getUserById(userId);

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        String normalizedPhone = phone.trim();

        userRepository.findByPhone(normalizedPhone)
                .ifPresent(existingUser -> {
                    if (!existingUser.getUserId().equals(userId)) {
                        throw new IllegalArgumentException(
                                "Phone number is already registered."
                        );
                    }
                });

        user.setFullName(fullName.trim());
        user.setPhone(normalizedPhone);

        return userRepository.save(user);
    }
}
