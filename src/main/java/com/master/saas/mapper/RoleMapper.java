package com.master.saas.mapper;

import com.master.saas.dto.RoleDTO;
import com.master.saas.entity.security.Role;
import com.master.saas.entity.security.Permission;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class RoleMapper {

    // Entity → DTO
    public static RoleDTO toDTO(Role role) {
        if (role == null) return null;

        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
//        dto.setCreatedAt(role.getCreatedAt());
//        dto.setUpdatedAt(role.getUpdatedAt());

        // Convert Set<Permission> → Set<String>
        if (role.getPermissions() != null) {
            dto.setPermissions(
                    role.getPermissions()
                            .stream()
                            .map(Permission::getName)
                            .collect(Collectors.toSet())
            );
        }

        return dto;
    }

    // DTO → Entity (permissions passed from service layer)
    public static Role toEntity(RoleDTO dto, Set<Permission> permissions) {
        if (dto == null) return null;

        Role role = new Role();
        role.setId(dto.getId());
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());

        role.setPermissions(
                permissions != null ? permissions : new HashSet<>()
        );

        return role;
    }
}