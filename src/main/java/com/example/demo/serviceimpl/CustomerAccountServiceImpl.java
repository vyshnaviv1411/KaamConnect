package com.example.demo.serviceimpl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CustomerAccountResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CustomerAccountService;

@Service
public class CustomerAccountServiceImpl
        implements CustomerAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerAccountResponse getAccount(Long userId) {

        User user = getCustomer(userId);

        return convertToResponse(user);
    }

    @Override
    @Transactional
    public CustomerAccountResponse deactivateAccount(
            Long userId, String password) {

        User user = getCustomer(userId);

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only active accounts can be deactivated");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException(
                    "Incorrect password");
        }

        user.setAccountStatus(AccountStatus.INACTIVE);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    private User getCustomer(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Customer account not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ResourceNotFoundException(
                    "Customer account not found");
        }

        return user;
    }

    private CustomerAccountResponse convertToResponse(User user) {

        return new CustomerAccountResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAccountStatus()
        );
    }
}