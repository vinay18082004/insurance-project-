package com.mphasis.auth_service.dto;
import java.util.List;
import lombok.*;

@Getter 
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class LoginResponse {
    private String token;
    private String tokenType;
    private Long expiresIn;
    private String email;
    private List<String> roles;

}
