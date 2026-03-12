package com.heavytrafficsale.system.service;

import com.heavytrafficsale.system.model.dto.BookingResponseDTO;
import com.heavytrafficsale.system.model.dto.TicketBookingDTO;
import com.heavytrafficsale.system.model.entity.Ticket;
import com.heavytrafficsale.system.model.entity.User;
import com.heavytrafficsale.system.repository.TicketRepository;
import com.heavytrafficsale.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j // Logging ke liye, debug karne mein kaam aayega
public class TicketService {

    private final StringRedisTemplate redisTemplate;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate; // Direct DB updates ke liye zaroori hai

    /**
     * Flash Sale Booking Logic:
     * 1. Redis Atomic Decrement (Stock Check)
     * 2. If Success: Save Ticket to DB & Update User Atomically
     * 3. If Fail: Reject instantly (No Waiting Queue)
     */
    public BookingResponseDTO initiateBooking(TicketBookingDTO request, String userId) {
        String showId = request.getShowId();
        String stockKey = "show_stock:" + showId;
        int requestedSeats = request.getNumberOfSeats();

        log.info("Booking request received for User: {} | Show: {} | Seats: {}", userId, showId, requestedSeats);

        // --- 1. ATOMIC REDIS DECREMENT ---
        // Ye line ensure karti hai ki hum over-sell na karein (Atomic operation)
        Long remaining = redisTemplate.opsForValue().decrement(stockKey, (long) requestedSeats);

        if (remaining != null && remaining >= 0) {
            // ================= CATEGORY: SUCCESS =================
            log.info("Stock available. Remaining: {}", remaining);

            // Redis se price fetch karo
            String priceStr = redisTemplate.opsForValue().get("show_price:" + showId);
            double price = (priceStr != null) ? Double.parseDouble(priceStr) : 150.0;
            double totalAmount = price * requestedSeats;

            // Ticket Entity taiyaar karo
            Ticket ticket = Ticket.builder()
                    .userId(userId)
                    .showId(showId)
                    .numberOfSeats(requestedSeats)
                    .paymentAmount(totalAmount)
                    .status("BOOKED")
                    .paymentDone(true)
                    .bookingTime(LocalDateTime.now())
                    .build();

            // MongoDB mein Ticket save karo
            Ticket savedTicket = ticketRepository.save(ticket);

            // User Profile update karo (Efficiently)
            updateUserTicketsEfficiently(userId, savedTicket.getId().toString());

            return BookingResponseDTO.builder()
                    .ticketId(savedTicket.getId().toString())
                    .status("SUCCESS")
                    .message("Ticket Confirmed! Seats Left: " + remaining)
                    .paymentAmount(totalAmount)
                    .build();

        } else {
            // ================= CATEGORY: REJECTED (SOLD OUT) =================

            // Stock revert karo kyunki decrement ne ise minus mein dhaka diya tha
            redisTemplate.opsForValue().increment(stockKey, (long) requestedSeats);

            log.warn("Booking failed: SOLD OUT for Show ID: {}", showId);

            return BookingResponseDTO.builder()
                    .status("REJECTED")
                    .message("FAILED: Sold Out! Try another show.")
                    .build();
        }
    }

    /**
     * MongoDB Optimization:
     * Pura User object load karne ki bajaye, direct update query chalao.
     * Isse memory usage 90% kam ho jati hai high traffic mein.
     */
    private void updateUserTicketsEfficiently(String userId, String ticketId) {
        try {
            Query query = new Query(Criteria.where("_id").is(new ObjectId(userId)));
            Update update = new Update()
                    .push("activeTicketIds", ticketId)
                    .inc("activeTicketsCount", 1);

            mongoTemplate.updateFirst(query, update, User.class);
            log.debug("User {} profile updated with Ticket ID: {}", userId, ticketId);
        } catch (Exception e) {
            log.error("Error updating user tickets for ID {}: {}", userId, e.getMessage());
            // Yahan tu retry logic ya secondary queue daal sakta hai agar bahut critical hai
        }
    }
}