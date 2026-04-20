package com.master.saas.jwt;

import com.master.saas.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        com.master.saas.entity.security.User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<GrantedAuthority> authorities = user.getRoles().stream()
                .flatMap(role -> {
                    // Ensure single ROLE_ prefix
                    String roleName = role.getName().startsWith("ROLE_") ? role.getName() : "ROLE_" + role.getName();
                    GrantedAuthority roleAuthority = new SimpleGrantedAuthority(roleName);

                    Stream<GrantedAuthority> permissionAuthorities = role.getPermissions().stream()
                            .map(p -> new SimpleGrantedAuthority(p.getName()));

                    return Stream.concat(permissionAuthorities, Stream.of(roleAuthority));
                })
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),        // account enabled
                true,                    // accountNonExpired
                true,                    // credentialsNonExpired
                user.isAccountNonLocked(), // accountNonLocked
                authorities
        );
    }
}