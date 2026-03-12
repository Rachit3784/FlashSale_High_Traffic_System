package com.heavytrafficsale.system.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "shows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show {

    @Id
    private ObjectId id;

    private String movieName;

    private LocalDateTime timing;

    private String theaterName;

    private double price;
    private String status;
    private int availableTickets;
    private int totalTickets;
    private String createdByAdminId;
    private String SaleId;
}

