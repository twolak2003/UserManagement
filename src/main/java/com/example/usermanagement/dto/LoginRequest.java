package com.example.usermanagement.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequest {
    // getters and setters
    private String email;
    private String password;

}
