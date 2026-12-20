package com.anil.ecommerce.authenticationservice.service;

import com.anil.ecommerce.authenticationservice.dto.RegisterRequest;
import com.anil.ecommerce.authenticationservice.entity.AppUser;
import com.anil.ecommerce.authenticationservice.entity.Role;
import com.anil.ecommerce.authenticationservice.repository.UserRepository;
import com.anil.ecommerce.authenticationservice.security.JwtService;

import com.anil.ecommerce.authenticationservice.dto.LoginRequest;
import com.anil.ecommerce.authenticationservice.dto.AuthResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_shouldSaveUserSuccessfully() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                " John Doe ",
                " JOHN@EXAMPLE.COM ",
                "Password@123"
        );

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password@123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        AppUser savedUser = userService.registerUser(request);

        // Assert
        assertNotNull(savedUser);

        assertEquals("John Doe", savedUser.getName());
        assertEquals("john@example.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());

        assertEquals(Role.USER, savedUser.getRole());
        assertTrue(savedUser.getEnabled());

        // Verify interactions
        verify(userRepository).existsByEmail("john@example.com");

        verify(passwordEncoder).encode("Password@123");

        verify(userRepository).save(any(AppUser.class));
    }

    @Test
    void registerUser_shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "John Doe",
                "john@example.com",
                "Password@123"
        );

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(request)
        );

        assertEquals(
                "Email is already registered",
                exception.getMessage()
        );

        // Verify
        verify(userRepository).existsByEmail("john@example.com");

        verify(userRepository, never()).save(any(AppUser.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void login_shouldReturnAuthResponseWhenCredentialsAreValid() {

        // Arrange
        LoginRequest request = new LoginRequest(
                " JOHN@EXAMPLE.COM ",
                "Password@123"
        );

        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);
        user.setEnabled(true);

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(
                new UsernamePasswordAuthenticationToken(
                        "john@example.com",
                        null
                )
        );

        when(userRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("mock-access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("mock-refresh-token");

        // Act
        AuthResponse response = userService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(user.getId(), response.userId());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        assertEquals("USER", response.role());
        assertEquals("mock-access-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("mock-refresh-token", response.refreshToken());

        // Verify
        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtService).generateToken("john@example.com");
        verify(refreshTokenService).createRefreshToken(user);
    }

    @Test
    void login_shouldThrowExceptionWhenCredentialsAreInvalid() {

        // Arrange
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "WrongPassword@123"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThrows(
                BadCredentialsException.class,
                () -> userService.login(request)
        );

        // Verify
        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void login_shouldThrowExceptionWhenUserAccountIsDisabled() {

        // Arrange
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "Password@123"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new DisabledException("User account is disabled"));

        // Act & Assert
        assertThrows(
                DisabledException.class,
                () -> userService.login(request)
        );

        // Verify
        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);

        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void refreshAccessToken_shouldReturnNewTokensWhenRefreshTokenIsValid() {

        // Arrange
        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);
        user.setEnabled(true);

        String oldRefreshToken = "old-refresh-token";
        String newRefreshToken = "new-refresh-token";

        RefreshTokenService.RotationResult rotationResult =
                new RefreshTokenService.RotationResult(
                        user,
                        newRefreshToken
                );

        when(refreshTokenService.rotateRefreshToken(oldRefreshToken))
                .thenReturn(rotationResult);

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("new-access-token");

        // Act
        AuthResponse response =
                userService.refreshAccessToken(oldRefreshToken);

        // Assert
        assertNotNull(response);

        assertEquals(user.getId(), response.userId());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        assertEquals("USER", response.role());

        assertEquals("new-access-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(newRefreshToken, response.refreshToken());

        // Verify
        verify(refreshTokenService).rotateRefreshToken(oldRefreshToken);

        verify(jwtService).generateToken("john@example.com");
    }
}
