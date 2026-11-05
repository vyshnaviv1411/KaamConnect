
package com.example.demo.config;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Component
@ConditionalOnProperty(
        name = "app.admin-bootstrap.enabled",
        havingValue = "true"
)
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10,15}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final String email;
    private final String fullName;
    private final String phone;
    private final String password;

    public AdminBootstrapRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Environment environment) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        this.email = environment.getProperty("app.admin-bootstrap.email");
        this.fullName = environment.getProperty("app.admin-bootstrap.name");
        this.phone = environment.getProperty("app.admin-bootstrap.phone");
        this.password = environment.getProperty("app.admin-bootstrap.password");
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // Do not create another administrator if one already exists.
        if (userRepository.existsByRole(Role.ADMIN)) {
            logger.info("An administrator already exists. Bootstrap skipped.");
            return;
        }

        validateConfiguration();

        String normalizedEmail = email.trim().toLowerCase();
        String normalizedName = fullName.trim();
        String normalizedPhone = phone.trim();

        if (userRepository.existsByEmail(normalizedEmail)
                || userRepository.existsByPhone(normalizedPhone)) {

            throw new IllegalStateException(
                    "Admin bootstrap email or phone is already registered."
            );
        }

        User admin = new User();

        admin.setFullName(normalizedName);
        admin.setEmail(normalizedEmail);
        admin.setPhone(normalizedPhone);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);

        userRepository.save(admin);

        logger.info("Initial administrator account created successfully.");
    }

    private void validateConfiguration() {

        if (isBlank(email)
                || isBlank(fullName)
                || isBlank(phone)
                || isBlank(password)) {

            throw new IllegalStateException(
                    "Admin bootstrap configuration is incomplete."
            );
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalStateException(
                    "Admin bootstrap email is invalid."
            );
        }

        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new IllegalStateException(
                    "Admin bootstrap phone must contain 10 to 15 digits."
            );
        }

        if (fullName.trim().length() > 100) {
            throw new IllegalStateException(
                    "Admin bootstrap name cannot exceed 100 characters."
            );
        }

        if (password.length() < 12) {
            throw new IllegalStateException(
                    "Bootstrap password must contain at least 12 characters."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
