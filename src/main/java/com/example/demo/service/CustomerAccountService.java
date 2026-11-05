package com.example.demo.service;

import com.example.demo.dto.CustomerAccountResponse;

public interface CustomerAccountService {

    CustomerAccountResponse getAccount(Long userId);

    CustomerAccountResponse deactivateAccount(
            Long userId, String password);
}