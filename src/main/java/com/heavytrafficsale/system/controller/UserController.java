package com.heavytrafficsale.system.controller;

import com.heavytrafficsale.system.model.dto.UserRegistrationDTO;
import com.heavytrafficsale.system.model.dto.LoginRequestDTO;
import com.heavytrafficsale.system.model.dto.UserResponseDTO;
import com.heavytrafficsale.system.model.entity.User;
import com.heavytrafficsale.system.service.UserService;
import com.heavytrafficsale.system.service.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true") // React ke liye specific
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody UserRegistrationDTO dto) {
        try {
            return ResponseEntity.ok(userService.registerUser(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO dto, HttpServletResponse response) {
        User user = userService.loginUser(dto);
        if (user == null) return ResponseEntity.status(401).body("Invalid Email or Password");

        String token = jwtService.generateToken(user.getEmail());

        // HttpOnly Cookie for Security
        Cookie cookie = new Cookie("jwt_token", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(36000); // 10 Hours
        response.addCookie(cookie);

        UserResponseDTO responseDTO = UserResponseDTO.builder()
                .userId(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(token)
                .build();

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/me")
    public ResponseEntity<?> loginWithCookie(@CookieValue(name = "jwt_token", required = false) String token) {
        if (token == null) return ResponseEntity.status(401).body("Not Authenticated");

        try {
            String email = jwtService.extractEmail(token);
            // User details fetch logic here
            return ResponseEntity.ok("Welcome back " + email);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Session Expired");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt_token", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        return ResponseEntity.ok("Logged out");
    }
}