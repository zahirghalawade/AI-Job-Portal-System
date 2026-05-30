package com.project.aijobportal.auth;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        if ("admin".equals(username)) {
            return User.builder()
                    .username("admin")
                    .password("")
                    .roles("ADMIN")
                    .build();
        }

        return User.builder()
                .username(username)
                .password("")
                .roles("USER")
                .build();
    }
}