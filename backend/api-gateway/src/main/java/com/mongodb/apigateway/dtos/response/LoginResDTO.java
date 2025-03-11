package com.mongodb.apigateway.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResDTO {
    private String refreshToken;
    private String accessToken;
}
