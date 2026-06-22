package com.bank.controller;

import com.bank.dto.UserCreateRequest;
import com.bank.security.JwtUtil;
import org.springdoc.core.service.RequestBodyService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public String login(@RequestBody UserCreateRequest request) {

        System.out.println("LOGIN START");

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        System.out.println("AUTH SUCCESS");

        String token = jwtUtil.generateToken(request.getUsername());

        System.out.println("TOKEN CREATED");

        return token;
    }
    }

