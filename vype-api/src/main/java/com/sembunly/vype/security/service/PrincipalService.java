package com.sembunly.vype.security.service;

import com.sembunly.vype.modules.user.entity.User;
import com.sembunly.vype.modules.user.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PrincipalService implements UserDetailsService {
    private final UserRepository users;

    public PrincipalService(UserRepository users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String id) throws UsernameNotFoundException {
        User user;
        try {
            user = users.findById(UUID.fromString(id)).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        } catch (IllegalArgumentException ex) {
            throw new UsernameNotFoundException("User not found");
        }
        if (!user.isUsable()) throw new UsernameNotFoundException("User is unavailable");
        return new AuthPrincipal(user.getId(), user.getUsername(), user.getPasswordHash(), user.getRole());
    }
}
