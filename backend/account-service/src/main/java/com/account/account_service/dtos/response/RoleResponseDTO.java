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
    @Size(min = 5, max = 5)
    @Indexed(unique = true)
    private String roleId;
    @Indexed(unique = true)
    @Size(min = 4, max = 10)
    private String roleName;
    @Size(max = 255)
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

    public RoleEntity toRoleEntity() {
        return RoleEntity.builder()
                .id(new ObjectId())
                .roleId(roleId)
                .roleName(roleName)
                .description(description)
                .created(created == null ? DateUtil.getCurrentByTimeZone(ZoneId.of("UTC")) : created)
                .updated(updated == null ? DateUtil.getCurrentByTimeZone(ZoneId.of("UTC")) : updated)
                .build();
    }
}