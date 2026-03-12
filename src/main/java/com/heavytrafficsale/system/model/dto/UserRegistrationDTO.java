package com.heavytrafficsale.system.model.dto;


import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


@Data
@Builder

@NoArgsConstructor  // <--- Ye missing tha, ise add karo
@AllArgsConstructor
public class UserRegistrationDTO {

    private String username;
    private String fullName;
    private String email;
    private String password;
    private String role;

}