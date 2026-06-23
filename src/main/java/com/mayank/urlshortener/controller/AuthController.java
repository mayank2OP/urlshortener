package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.dto.LoginRequest;
import com.mayank.urlshortener.dto.LoginResponse;
import com.mayank.urlshortener.dto.RegisterRequest;
import com.mayank.urlshortener.dto.RegisterResponse;
import com.mayank.urlshortener.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Login User")
    @PostMapping("/login")
    public LoginResponse login(
            @Valid
            @RequestBody
            LoginRequest request) {

        return userService.login(request);
    }

    @Operation(summary = "Register User")
    @PostMapping("/register")
    public RegisterResponse register(
            @Valid
            @RequestBody
            RegisterRequest request) {

        return userService.register(request);
    }
}