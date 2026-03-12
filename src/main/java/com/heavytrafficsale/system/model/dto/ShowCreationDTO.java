package com.heavytrafficsale.system.model.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowCreationDTO {
    private String movieName;
    private String theaterName;
    private LocalDateTime timing;
    private double price;
    private int totalTickets;

}
