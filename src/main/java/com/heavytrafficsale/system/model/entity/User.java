package com.heavytrafficsale.system.model.entity;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;
import java.util.ArrayList;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private ObjectId id;
    private String username;
    private String fullName;
    private String email;
    private String password;
    private String role; // ROLE_USER, ROLE_ADMIN

    // Counters for quick dashboard stats
    private int totalBuyedTicketsCount;
    private int activeTicketsCount;
    private int expiredTicketsCount;

    // Lists of Ticket IDs (Referencing the Ticket Collection)
    // Inmein hum Ticket ki MongoDB ID store karenge
    @Builder.Default
    private List<String> activeTicketIds = new ArrayList<>();

    @Builder.Default
    private List<String> expiredTicketIds = new ArrayList<>();

    @Builder.Default
    private List<String> totalTicketHistoryIds = new ArrayList<>();
}