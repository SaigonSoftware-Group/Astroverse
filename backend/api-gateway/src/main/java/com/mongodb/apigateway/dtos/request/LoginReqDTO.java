package com.mongodb.apigateway.dtos.request;

import com.mongodb.apigateway.annotations.Password;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginReqDTO {
    @Size(min = 8, max = 20, message = "Invalid username")
    @NotBlank
    @NotNull
    private String username;

    @Password(message = "Invalid password")
    private String password;
}
