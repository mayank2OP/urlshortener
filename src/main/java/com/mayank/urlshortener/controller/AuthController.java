package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.dto.RegisterRequest;
import com.mayank.urlshortener.dto.RegisterResponse;
import com.mayank.urlshortener.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.mayank.urlshortener.dto.LoginRequest;
import com.mayank.urlshortener.dto.LoginResponse;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(
            UserService userService) {

        this.userService = userService;
    }
    @PostMapping("/login")
    public LoginResponse login(
            @Valid
            @RequestBody
            LoginRequest request) {

        return userService.login(
                request
        );
    }

    @PostMapping("/register")
    public RegisterResponse register(
            @Valid
            @RequestBody
            RegisterRequest request) {

        return userService.register(
                request);
    }
}