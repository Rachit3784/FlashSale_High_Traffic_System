package com.heavytrafficsale.system.controller;

import com.heavytrafficsale.system.model.dto.BookingResponseDTO;
import com.heavytrafficsale.system.model.dto.TicketBookingDTO;
import com.heavytrafficsale.system.repository.TicketRepository;
import com.heavytrafficsale.system.service.JwtService;
import com.heavytrafficsale.system.service.TicketService;

import com.heavytrafficsale.system.model.entity.User;
import com.heavytrafficsale.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {


    private final TicketService ticketService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;

    private final AtomicInteger requestCounter = new AtomicInteger(0);
    int currentReq = requestCounter.incrementAndGet();




    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(
            @RequestBody TicketBookingDTO bookingDTO,
            @CookieValue(name = "jwt_token", required = false) String token) {


        int currentReq = requestCounter.incrementAndGet();

        String currentStock = redisTemplate.opsForValue().get("show_stock:" + bookingDTO.getShowId());

        System.out.println("📥 Req #" + currentReq + " \t| 🎫 Remaining Stock: " + (currentStock != null ? currentStock : "0"));


        // 1. Basic Token Check
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(401).body("Error: Login required to book tickets!");
        }

        try {
            // 2. Extract Email/User from Token
            String email = jwtService.extractEmail(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 3. Call Service with Verified UserId
            BookingResponseDTO response = ticketService.initiateBooking(bookingDTO, user.getId().toString());

            if ("ERROR".equals(response.getStatus())) {
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal Server Error: " + e.getMessage());
        }
    }
}