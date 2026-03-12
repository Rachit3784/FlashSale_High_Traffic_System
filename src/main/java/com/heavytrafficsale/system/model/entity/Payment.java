package com.heavytrafficsale.system.model.entity;


import lombok.Builder;
import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "payments")
@Data
@Builder
public class Payment {
    @Id
    private ObjectId id;
    private String ticketId;
    private String userEmail;
    private double amount;
    private String status; // PENDING, SUCCESS, FAILED
    private LocalDateTime createdAt;
}