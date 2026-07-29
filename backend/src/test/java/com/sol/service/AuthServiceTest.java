package com.sol.service;

import com.sol.TestFixtures;
import com.sol.dto.LoginRequestDTO;
import com.sol.dto.UserRequestDTO;
import com.sol.entity.Role;
import com.sol.entity.User;
import com.sol.exception.ConflictException;
import com.sol.repository.UserRepository;
import com.sol.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesClientWithNormalizedEmail() {
        UserRequestDTO request = new UserRequestDTO("Maria", "  MARIA@Example.COM  ", "password123");
        when(userRepository.existsByEmail("maria@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });

        var response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("maria@example.com");
        assertThat(savedUser.getRole()).isEqualTo(Role.CLIENT);
        assertThat(savedUser.getSenha()).isEqualTo("hashed");
        assertThat(response.email()).isEqualTo("maria@example.com");
        assertThat(response.role()).isEqualTo(Role.CLIENT);
    }

    @Test
    void registerBlocksDuplicatedEmail() {
        when(userRepository.existsByEmail("maria@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new UserRequestDTO("Maria", "MARIA@example.com", "password123")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Email already registered");
    }

    @Test
    void loginWithValidCredentialsGeneratesToken() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        when(userRepository.findByEmail("maria@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getSenha())).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(7200L);

        var response = authService.login(new LoginRequestDTO("  MARIA@example.com ", "password123"));

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(7200L);
    }

    @Test
    void loginWithInvalidCredentialsFails() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        when(userRepository.findByEmail("maria@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", user.getSenha())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequestDTO("maria@example.com", "wrong")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");
    }
}
