
package com.example.demo.service;

import java.util.Optional;

import com.example.demo.entity.User;

public interface UserService {

    User registerUser(User user);

    Optional<User> getUserByEmail(String email);

    Optional<User> getUserByPhone(String phone);

    boolean emailExists(String email);

    boolean phoneExists(String phone);
    
    User authenticateUser(String email, String password);
    

User getUserById(Long userId);

User updateUserProfile(
    Long userId,
    String fullName,
    String phone
);


}

