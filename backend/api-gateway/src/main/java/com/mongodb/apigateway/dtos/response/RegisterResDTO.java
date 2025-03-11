package com.mongodb.apigateway.dtos.response;

import java.time.ZoneId;
import java.util.Date;

import com.astro.shared.grpc.RegisterResponse;
import com.mongodb.apigateway.utils.DateUtil;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterReqDTO {
    private String accountId;
    private String username;
    private String email;
    private String alias;
    private Date created;
    private Date updated;

    public RegisterReqDTO(RegisterResponse accountEntity) {
        this.accountId = accountEntity.getAccountId();
        this.created = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));
        this.updated = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));
    }
}
