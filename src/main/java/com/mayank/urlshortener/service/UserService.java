package com.mayank.urlshortener.service;

import com.mayank.urlshortener.dto.UserRegistrationRequest;
import com.mayank.urlshortener.dto.UserResponse;
import com.mayank.urlshortener.entity.User;
import com.mayank.urlshortener.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.mayank.urlshortener.exception.UserNotFoundException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id));
    }

    public UserResponse createUser(UserRegistrationRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}