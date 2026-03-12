package com.heavytrafficsale.system.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "admin_dashboard")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Admin{
    @Id
    private String id;

    private String userId; // Reference to User (ROLE_ADMIN)

    // Earning Metrics
    private double totalEarning;
    private double currentSaleEarning;

    //system matrics
    private double systemLoad;
    private int waitingQueueSize;


    // Sale & Show Metrics
    private int totalLaunchedSales;
    private String currentLiveSaleId;
    private List<String> saleHistoryIds; // History of all sales

    private int totalShowsLaunched;
    private String currentShowId;
    private List<String> showHistoryIds;

    // Traffic Metrics (For Graphs)
    private long totalRequestsReceived;
    private long totalTicketsSold;
    private long totalRejectedRequests;

    // Timestamps
    private LocalDateTime lastUpdated;
}