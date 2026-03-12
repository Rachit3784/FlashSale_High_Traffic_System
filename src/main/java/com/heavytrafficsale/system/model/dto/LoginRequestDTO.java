package com.heavytrafficsale.system.model.dto;

import lombok.Data;


@Data
public class LoginRequestDTO {
    private String email;
    private String password;
}