package com.heavytrafficsale.system.service;

import com.heavytrafficsale.system.model.dto.UserRegistrationDTO;
import com.heavytrafficsale.system.model.dto.LoginRequestDTO;
import com.heavytrafficsale.system.model.dto.UserResponseDTO;
import com.heavytrafficsale.system.model.entity.User;
import com.heavytrafficsale.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService; // Injected JwtService

    public UserResponseDTO registerUser(UserRegistrationDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Error: Email already registered!");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .role(dto.getRole())
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser.getEmail());

        return UserResponseDTO.builder()
                .userId(savedUser.getId().toString())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .token(token).role(savedUser.getRole()).build();

    }

    public User loginUser(LoginRequestDTO dto) {
        return userRepository.findByEmail(dto.getEmail())
                .filter(user -> user.getPassword().equals(dto.getPassword()))
                .orElse(null);
    }
}