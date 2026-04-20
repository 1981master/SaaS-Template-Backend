package com.master.saas.mapper;

import com.master.saas.dto.PermissionDTO;
import com.master.saas.entity.security.Permission;

public class PermissionMapper {

    // Entity → DTO
    public static PermissionDTO toDTO(Permission permission) {
        if (permission == null) return null;

        PermissionDTO dto = new PermissionDTO();
        dto.setId(permission.getId());
        dto.setName(permission.getName());
        dto.setDescription(permission.getDescription());
//        dto.setCreatedAt(permission.getCreatedAt());
//        dto.setUpdatedAt(permission.getUpdatedAt());

        return dto;
    }

    // DTO → Entity
    public static Permission toEntity(PermissionDTO dto) {
        if (dto == null) return null;

        Permission permission = new Permission();
        permission.setId(dto.getId());
        permission.setName(dto.getName());
        permission.setDescription(dto.getDescription());

        // createdAt/updatedAt usually handled automatically
        return permission;
    }
}