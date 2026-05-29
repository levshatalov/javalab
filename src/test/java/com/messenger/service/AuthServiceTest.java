package com.messenger.service;

import com.messenger.config.JwtTokenProvider;
import com.messenger.dto.AuthRequest;
import com.messenger.dto.AuthResponse;
import com.messenger.dto.CreateUserRequest;
import com.messenger.entity.Role;
import com.messenger.entity.User;
import com.messenger.repository.UserRepository;
import com.messenger.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleService roleService;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private AuthRequest authRequest;
    private CreateUserRequest registerRequest;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        Role defaultRole = TestDataFactory.createTestRole("ROLE_USER");
        testUser = TestDataFactory.createTestUser();
        testUser.setRoles(Set.of(defaultRole));

        authRequest = TestDataFactory.createTestAuthRequest();
        registerRequest = TestDataFactory.createTestCreateUserRequest();

        authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(testUser.getUsername());
    }

    @Test
    void login_shouldReturnAuthResponse_whenValidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByUsername(authRequest.getUsername())).thenReturn(Optional.of(testUser));

        AuthResponse response = authService.login(authRequest);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        Role defaultRole = TestDataFactory.createTestRole("ROLE_USER");

        when(userRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(roleService.getDefaultRole()).thenReturn(defaultRole);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByUsername(registerRequest.getUsername())).thenReturn(Optional.of(testUser));

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowException_whenUsernameExists() {
        when(userRepository.existsByUsername(registerRequest.getUsername())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Username already exists");
    }
}
