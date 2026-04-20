package com.master.saas.service;

import com.master.saas.entity.security.Role;
import com.master.saas.entity.security.Permission;

import com.master.saas.repository.PermissionRepository;
import com.master.saas.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RolePermissionService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RolePermissionService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role createRole(String name, String description) {
        Role role = new Role(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    public Optional<Role> getRole(Long id) {
        return roleRepository.findById(id);
    }

    public Role updateRole(Long id, String name, String description) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    public Permission createPermission(String name, String description) {
        Permission permission = new Permission(name);
        permission.setDescription(description);
        return permissionRepository.save(permission);
    }

    public void deletePermission(Long id) {
        permissionRepository.deleteById(id);
    }

    // assign and/or remove permissions to role
    public Role assignPermissionsToRole(Long roleId, Set<Long> permissionIds) {
        Role role = roleRepository.findById(roleId).orElseThrow(() -> new RuntimeException("Role not found"));
        Set<Permission> permissions = permissionRepository.findAllById(permissionIds).stream().collect(java.util.stream.Collectors.toSet());
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }
}