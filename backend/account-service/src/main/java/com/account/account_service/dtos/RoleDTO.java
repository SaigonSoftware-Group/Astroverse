package com.account.account_service.dtos;

import java.util.Date;

import org.bson.types.ObjectId;

import com.account.account_service.models.RoleEntity;

public record RoleDTO(
        String id,
        String name,
        String description,
        Date created,
        Date updated) {
    public RoleDTO(RoleEntity roleEntity) {
        this(roleEntity.getId().toString(), roleEntity.getName(), roleEntity.getDescription(), roleEntity.getCreated(),
                roleEntity.getUpdated());
    }

    public RoleEntity toRoleEntity() {
        return RoleEntity.builder()
                .id(this.id == null ? null : new ObjectId(id))
                .name(this.name)
                .description(this.description)
                .created(this.created)
                .updated(this.updated)
                .build();
    }

    public boolean isValid() {
        return this.name != null && this.name.isEmpty() && this.description != null && this.description.isEmpty();
    }
}