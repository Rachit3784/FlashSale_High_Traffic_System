package com.heavytrafficsale.system.model.entity;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {
    @Id
    private ObjectId id;

    private String showId;
    private String userId;
    private String saleId;

    private int numberOfSeats;
    private double paymentAmount;
    private boolean paymentDone; // false until payment success

    // Status: PENDING_PAYMENT, BOOKED, EXPIRED, CANCELLED
    private String status;

    private LocalDateTime bookingTime;
    private LocalDateTime expiryTime; // now + 6 minutes
    private String transactionId;
}