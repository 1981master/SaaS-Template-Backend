package com.master.saas.service;

import com.master.saas.dto.UserDTO;
import com.master.saas.entity.security.Role;
import com.master.saas.entity.security.User;
import com.master.saas.mapper.UserMapper;
import com.master.saas.repository.RoleRepository;
import com.master.saas.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create user from DTO
    public UserDTO createUser(UserDTO dto) {
        // Fetch roles from DB
        Set<Role> roles = dto.getRoles().stream()
                .map(roleName -> roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                .collect(Collectors.toSet());

        // Map DTO → Entity
        User user = UserMapper.toEntity(dto, roles);

        // Hash password before saving
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Save user
        user = userRepository.save(user);

        // Return DTO
        return UserMapper.toDTO(user);
    }

    // Get all users
    public java.util.List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    // Find user by username
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return UserMapper.toDTO(user);
    }
    public UserDTO updateUser(Long id, UserDTO dto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update allowed fields only
        if (dto.getFirstName() != null) existingUser.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) existingUser.setLastName(dto.getLastName());
        if (dto.getEmail() != null) existingUser.setEmail(dto.getEmail());
        if (dto.getPhoneNumber() != null) existingUser.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getUsername() != null) existingUser.setUsername(dto.getUsername());

        existingUser.setUpdatedAt(LocalDateTime.now());

        // Do NOT update password or permissions
        User saved = userRepository.save(existingUser);
        return UserMapper.toDTO(saved);
    }

    public boolean deleteUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return false;
        }
        userRepository.delete(userOpt.get());
        return true;
    }
}