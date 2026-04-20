package com.master.saas.controller;

import com.master.saas.dto.*;
import com.master.saas.entity.security.Role;
import com.master.saas.entity.security.User;
import com.master.saas.jwt.JwtUtil;
import com.master.saas.mapper.UserMapper;
import com.master.saas.repository.RoleRepository;
import com.master.saas.repository.UserRepository;
import com.master.saas.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final RoleRepository roleRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder, UserService userService, RoleRepository roleRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if(userRepository.existsByUsername(request.getUsername().toUpperCase())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username already taken!"));
        }

        if(userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email already registered!"));
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User();
        user.setUsername(request.getUsername().toUpperCase());
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);
        user.setPhoneNumber(request.getPhoneNumber());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        // Assign ROLE_USER from seeded roles
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found in DB"));
        user.setRoles(Set.of(userRole));

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "User registered successfully!"));
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Logger logger = LoggerFactory.getLogger(AuthController.class);

        logger.info("Login attempt for username: {}", request.getUsername());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername().toUpperCase(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            logger.warn("Login failed: Bad credentials for username {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Login failed: Bad credentials"));
        } catch (Exception ex) {
            logger.error("Login error for username {}: {}", request.getUsername(), ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login failed: " + ex.getMessage()));
        }

        // Authentication successful → fetch the user
        User user = userRepository.findByUsername(request.getUsername().toUpperCase())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Convert to DTO
        UserDTO userDTO = UserMapper.toDTO(user);

        // Extract roles for JWT
        Set<String> roles = userDTO.getRoles();
        logger.info("User roles for JWT: {}", roles);

        // Use a mutable map for claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        logger.info("Claims passed to generateToken: {}", claims);

        // Generate JWT with roles
        String token = jwtUtil.generateToken(user.getUsername().toUpperCase(), claims, roles);
        logger.info("JWT generated successfully for username: {}", user.getUsername());

        // Return token + user data
        return ResponseEntity.ok(new LoginResponse(token, userDTO));
    }
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UserDTO> users = userService.getAllUsers();

            return ResponseEntity.ok(users);

        } catch (Exception e) {
            // Log error server-side (stack trace) but not user sensitive data
            logger.error("Failed to fetch all users", e);

            // Return proper HTTP status + generic message
            return ResponseEntity.status(500)
                    .body(Map.of(
                            "error", "Unable to fetch users",
                            "details", e.getMessage() // optional, can remove in production
                    ));
        }
    }
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        try {
            UserDTO updatedUser = userService.updateUser(id, userDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            logger.error("Failed to update user with id {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Unable to update user", "details", e.getMessage()));
        }
    }
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_DELETE')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            boolean deleted = userService.deleteUser(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "User not found"));
            }
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            logger.error("Failed to delete user with id {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unable to delete user", "details", e.getMessage()));
        }
    }
    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllRoles() {
        try {
            List<Role> roles = roleRepository.findAll(); // fetch all roles
            List<RoleDTO> roleDTOs = roles.stream()
                    .map(role -> {
                        RoleDTO dto = new RoleDTO();
                        dto.setId(role.getId());
                        dto.setName(role.getName());
                        dto.setDescription(role.getDescription());
//                        dto.setCreatedAt(role.getCreatedAt());
//                        dto.setUpdatedAt(role.getUpdatedAt());
                        // convert permissions to set of strings
                        if (role.getPermissions() != null) {
                            dto.setPermissions(role.getPermissions().stream()
                                    .map(p -> p.getName())
                                    .collect(java.util.stream.Collectors.toSet()));
                        } else {
                            dto.setPermissions(Set.of());
                        }
                        return dto;
                    })
                    .toList();

            return ResponseEntity.ok(roleDTOs);
        } catch (Exception e) {
            logger.error("Failed to fetch roles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unable to fetch roles", "details", e.getMessage()));
        }
    }
    // Update roles of a user
    @PutMapping("/updateRoles/{id}")
    @PreAuthorize("hasRole('ADMIN')") // only admins can assign roles
    public ResponseEntity<?> updateRoles(@PathVariable Long id, @RequestBody Set<String> rolesToAssign) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Fetch roles from DB by name
            Set<Role> newRoles = rolesToAssign.stream()
                    .map(roleName -> roleRepository.findByName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                    .collect(Collectors.toSet());

            user.setRoles(newRoles);

            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message", "Roles updated successfully",
                    "roles", newRoles.stream().map(Role::getName).toList()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}