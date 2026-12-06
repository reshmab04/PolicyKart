package com.secureinsure.dto.response;

import com.secureinsure.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String token;
    private String refreshToken;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
    private String message;
}
