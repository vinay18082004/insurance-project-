package com.mphasis.auth_service.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class LoginRequest {



    @NotBlank (message = "Email is mandatory")
    @Email( message="provide a valid email")
    private String email;
    
    @NotBlank (message = "Password is mandatory")
    private String password;

    
}
