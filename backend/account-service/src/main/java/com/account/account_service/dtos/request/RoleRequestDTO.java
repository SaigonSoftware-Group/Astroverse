package com.account.account_service.dtos.request;


import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.Indexed;

import com.account.account_service.models.RoleEntity;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequestDTO {
    @Indexed(unique = true)
    @Size(min = 4, max = 10)
    private String roleName;
    @Size(max = 255)
    private String description;

    public RoleEntity toRoleEntity() {
        return RoleEntity.builder()
                .id(new ObjectId())
                .roleName(roleName)
                .description(description)
                .build();
    }
}