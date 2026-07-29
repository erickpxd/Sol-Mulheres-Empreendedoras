package com.sol.service;

import com.sol.dto.AuthResponseDTO;
import com.sol.dto.LoginRequestDTO;
import com.sol.dto.UserRequestDTO;
import com.sol.dto.UserResponseDTO;
import com.sol.entity.Role;
import com.sol.entity.User;
import com.sol.exception.ConflictException;
import com.sol.repository.UserRepository;
import com.sol.security.JwtService;
import com.sol.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserResponseDTO register(UserRequestDTO request) {
        String normalizedEmail = EmailNormalizer.normalize(request.email());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Email already registered");
        }

        User user = new User();
        user.setNome(request.nome());
        user.setEmail(normalizedEmail);
        user.setSenha(passwordEncoder.encode(request.senha()));
        user.setRole(Role.CLIENT);

        User savedUser = userRepository.save(user);

        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getNome(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt()
        );
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String normalizedEmail = EmailNormalizer.normalize(request.email());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.senha(), user.getSenha())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return new AuthResponseDTO(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }
}
