package com.heavytrafficsale.system.model.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketBookingDTO {

    // Kaunsa show dekhna hai
    private String showId;



    // Kitni seats chahiye (User input: 1, 2, 5 etc.)
    private int numberOfSeats;

    /* Note: UserId hum yahan nahi lenge.
       Wo Security ke liye hum seedha JWT Token/Cookie se extract karenge.
    */
}