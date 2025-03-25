package com.account.account_service.dtos.request;

import java.time.ZoneId;

import org.bson.types.ObjectId;

import com.account.account_service.models.RoleEntity;
import com.account.account_service.utils.DateUtil;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdateReqDTO {

    @NotBlank(message = "Role ID is required")
    @Size(min = 7, max = 7, message = "Role ID must be 24 characters")
    @Schema(description = "Role ID", example = "ROL0001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleId;

    @NotBlank(message = "Role name is required")
    @Size(min = 4, max = 10, message = "Role name must be between 4 and 10 characters")
    @Schema(description = "Role name", example = "ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    @Schema(description = "Role name", example = "Admin role with full permissions", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    public RoleEntity toRoleEntity() {
        return RoleEntity.builder()
                .id(new ObjectId())
                .roleName(roleName)
                .description(description)
                .updated(DateUtil.getCurrentByTimeZone(ZoneId.of("UTC")))
                .build();
    }
}