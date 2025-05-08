package com.account.account_service.models;

import java.time.ZoneId;
import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.account.account_service.utils.DateUtil;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "role")
public class RoleEntity {
    @Id
    private ObjectId id;

    @NotNull
    @NotEmpty
    @Size(min = 5, max = 5)
    private String roleId;

    @Indexed(unique = true)
    private String roleName;

    @Size(max = 255)
    private String description;

    @Builder.Default
    private Date created = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));

    @Builder.Default
    private Date updated = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));
}
