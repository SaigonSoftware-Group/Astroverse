package com.account.account_service.dtos.response;

import java.time.ZoneId;
import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import com.account.account_service.models.RoleEntity;
import com.account.account_service.utils.DateUtil;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponseDTO {
    private String roleId;
    private String roleName;
    private String description;
    private Date created;
    private Date updated;

    public RoleResponseDTO(RoleEntity roleEntity) {
        this.roleId = roleEntity.getRoleId();
        this.roleName = roleEntity.getRoleName();
        this.description = roleEntity.getDescription();
        this.created = roleEntity.getCreated();
        this.updated = roleEntity.getUpdated();
    }
}