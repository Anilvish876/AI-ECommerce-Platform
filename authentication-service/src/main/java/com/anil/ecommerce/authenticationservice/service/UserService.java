package com.anil.ecommerce.authenticationservice.service;

import com.anil.ecommerce.authenticationservice.dto.RegisterRequest;
import com.anil.ecommerce.authenticationservice.dto.UserProfileResponse;
import com.anil.ecommerce.authenticationservice.entity.AppUser;
import com.anil.ecommerce.authenticationservice.entity.Role;
import com.anil.ecommerce.authenticationservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.anil.ecommerce.authenticationservice.dto.AuthResponse;
import com.anil.ecommerce.authenticationservice.dto.LoginRequest;
import com.anil.ecommerce.authenticationservice.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;


import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;



    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }


    @Transactional
    public AppUser registerUser(RegisterRequest request) {

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        AppUser user = new AppUser();

        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setEnabled(true);

        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {

        // 1. Authenticate user credentials
        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.password()
                )
        );

        // 2. Retrieve authenticated user
        AppUser user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 3. Generate JWT
        String accessToken =
                jwtService.generateToken(
                        user.getEmail(),
                        user.getId(),
                        user.getRole()
                );

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        // 4. Prepare authentication response
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                accessToken,
                "Bearer",
                refreshToken
        );
    }


    @Transactional
    public AuthResponse refreshAccessToken(String rawRefreshToken) {

        RefreshTokenService.RotationResult rotationResult =
                refreshTokenService.rotateRefreshToken(rawRefreshToken);

        AppUser user = rotationResult.user();

        String newAccessToken =
                jwtService.generateToken(
                        user.getEmail(),
                        user.getId(),
                        user.getRole()
                );

        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                newAccessToken,
                "Bearer",
                rotationResult.rawToken()
        );
    }


    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(String email) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }

}