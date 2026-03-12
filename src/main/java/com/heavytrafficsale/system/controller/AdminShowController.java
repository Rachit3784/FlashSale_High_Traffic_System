//package com.heavytrafficsale.system.controller;
//import com.heavytrafficsale.system.model.dto.ShowCreationDTO;
//import com.heavytrafficsale.system.model.entity.Show;
//import com.heavytrafficsale.system.model.entity.User;
//import com.heavytrafficsale.system.repository.UserRepository;
//import com.heavytrafficsale.system.service.JwtService;
//import com.heavytrafficsale.system.service.ShowService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//
//@RestController
//@RequestMapping("/api/v1/admin")
//@RequiredArgsConstructor
//@CrossOrigin(originPatterns = "http://localhost:[*]", allowCredentials = "true")
//public class AdminShowController {
//
//    private final ShowService showService;
//    private final JwtService jwtService;
//    private final UserRepository userRepository;
//
//
//    @PostMapping("/create-show")
//    public ResponseEntity<?> createShow(@RequestBody ShowCreationDTO showDto,
//                                        @CookieValue(name = "jwt_token", required = false) String token) {
//        // 1. Token Null Check pehle hi kar lo
//        if (token == null) {
//            return ResponseEntity.status(401).body("Error: JWT Cookie missing. Please Login first!");
//        }
//
//        try {
//            String email = jwtService.extractEmail(token);
//
//            User user = userRepository.findByEmail(email)
//                    .orElseThrow(() -> new RuntimeException("User not found in Database with email: " + email));
//
//            if (!"ROLE_ADMIN".equalsIgnoreCase(user.getRole())) {
//                return ResponseEntity.status(403).body("Error: Access Denied. User role is " + user.getRole());
//            }
//
//            Show createdShow = showService.createShow(showDto, user.getId().toString());
//            return ResponseEntity.ok(createdShow);
//
//        } catch (Exception e) {
//            // Console par poori error print hogi debugging ke liye
//            e.printStackTrace();
//
//            // Postman mein exact message jayega
//            return ResponseEntity.status(500).body("Exact Error: " + e.getLocalizedMessage());
//        }
//    }
//}




package com.heavytrafficsale.system.controller;

import com.heavytrafficsale.system.model.dto.SaleRequestDTO;
import com.heavytrafficsale.system.model.dto.ShowCreationDTO;
import com.heavytrafficsale.system.model.entity.Sale;
import com.heavytrafficsale.system.model.entity.Show;
import com.heavytrafficsale.system.model.entity.User;
import com.heavytrafficsale.system.repository.SaleRepository;
import com.heavytrafficsale.system.repository.ShowRepository;
import com.heavytrafficsale.system.repository.TicketRepository;
import com.heavytrafficsale.system.repository.UserRepository;
import com.heavytrafficsale.system.service.JwtService;
import com.heavytrafficsale.system.service.SaleService;
import com.heavytrafficsale.system.service.ShowService;
import com.heavytrafficsale.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "http://localhost:[*]", allowCredentials = "true")
public class AdminShowController {

    private final ShowService showService;
    private final SaleService saleService; // SaleService Inject kar di
    private final JwtService jwtService;
    private final UserRepository userRepository;

    private final TicketRepository ticketRepository;
    private final SaleRepository saleRepository;
    private final StringRedisTemplate redisTemplate;
    private final ShowRepository showRepository;

    @DeleteMapping("/reset-all")
    public String resetSystem() {
        // 1. Redis Flush
        redisTemplate.getConnectionFactory().getConnection().flushAll();

        // 2. Mongo Clear
        showRepository.deleteAll();
        ticketRepository.deleteAll();
        saleRepository.deleteAll();


        return "System Reset Successfull! Ab ekdum fresh sale launch karo.";
    }


    // ================= SHOW ENDPOINTS =================

    @PostMapping("/create-show")
    public ResponseEntity<?> createShow(@RequestBody ShowCreationDTO showDto,
                                        @CookieValue(name = "jwt_token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).body("Error: JWT Cookie missing. Please Login first!");
        }

        try {
            User user = getAuthenticatedAdmin(token);
            Show createdShow = showService.createShow(showDto, user.getId().toString());
            return ResponseEntity.ok(createdShow);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Exact Error: " + e.getLocalizedMessage());
        }
    }

    // ================= SALE ENDPOINTS =================

    // 1. Create Sale (Status: UPCOMING)
    @PostMapping("/create-sale")
    public ResponseEntity<?> createSale(@RequestBody SaleRequestDTO saleDto,
                                        @CookieValue(name = "jwt_token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).body("Error: JWT Cookie missing. Please Login first!");
        }

        try {
            User user = getAuthenticatedAdmin(token);
            Sale createdSale = saleService.createSale(saleDto, user.getId().toString());
            return ResponseEntity.ok(createdSale);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Exact Error: " + e.getLocalizedMessage());
        }
    }

    // 2. Launch Sale (Status: LIVE)
    @PostMapping("/launch-sale/{saleId}")
    public ResponseEntity<?> launchSale(@PathVariable String saleId,
                                        @CookieValue(name = "jwt_token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).body("Error: JWT Cookie missing. Please Login first!");
        }

        try {
            User user = getAuthenticatedAdmin(token);
            Sale launchedSale = saleService.launchSale(saleId, user.getId().toString());
            return ResponseEntity.ok(launchedSale);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Exact Error: " + e.getLocalizedMessage());
        }
    }

    // Helper Method: Baar baar Admin check karne ke liye
    private User getAuthenticatedAdmin(String token) {
        String email = jwtService.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        if (!"ROLE_ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Access Denied: Sirf Admin hi ye kaam kar sakta hai!");
        }
        return user;
    }
}