package com.account.account_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegainShareResDTO {
    private String username;
    private String address;
    private List<String> shares;
    private String password;
}
