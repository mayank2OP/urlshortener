package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.dto.UserRegistrationRequest;
import com.mayank.urlshortener.dto.UserResponse;
import com.mayank.urlshortener.entity.User;
import com.mayank.urlshortener.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping
    public UserResponse createUser(
            @Valid @RequestBody UserRegistrationRequest request) {

        return userService.createUser(request);
    }

    @GetMapping
    public List<User> getUsers() {
        return userService.getAllUsers();
    }
}