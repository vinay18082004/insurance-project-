package com.mphasis.auth_service.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RegisterRequest {

    @NotBlank (message = "Full name is mandatory")
    private String fullName;

    @NotBlank (message = "Email is mandatory")
    @Email(message = "Provide a valid email")
    private String email;

    @NotBlank (message = "Password is mandatory")
    private String password;

}
