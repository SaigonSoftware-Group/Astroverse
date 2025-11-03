package com.account.account_service.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllowPaymentReqDTO {
    private String address;
    private String username;
    private List<String> shares;
    private String password;
    private String oauth;
}
