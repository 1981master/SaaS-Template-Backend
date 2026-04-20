package com.master.saas.mapper;

import com.master.saas.dto.UserDTO;
import com.master.saas.entity.security.User;
import com.master.saas.entity.security.Role;

import java.util.HashSet;
import java.util.Set;

public class UserMapper {

    // Entity → DTO
    public static UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhoneNumber(user.getPhoneNumber());

        // Roles
        dto.setRoles(user.getRoles().stream()
                .map(Role::getName)
                .collect(java.util.stream.Collectors.toSet()));

        // Permissions
        dto.setPermissions(user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName())
                .collect(java.util.stream.Collectors.toSet()));

        return dto;
    }

    // DTO → Entity
    public static User toEntity(UserDTO dto, Set<Role> roles) {
        User user = new User();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        // Password should be set separately (hashed) for security
        user.setEnabled(dto.isEnabled());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRoles(roles != null ? roles : new HashSet<>());
        return user;
    }
}