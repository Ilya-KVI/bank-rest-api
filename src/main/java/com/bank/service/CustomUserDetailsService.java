package com.bank.service;

import com.bank.model.User;
import com.bank.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        System.out.println("SEARCH USER: " + username);

        Optional<User> optionalUser =
                userRepository.findByUsername(username);

        System.out.println("OPTIONAL FOUND: " + optionalUser.isPresent());

        User user = optionalUser.orElseThrow(
                () -> new UsernameNotFoundException("User not found")
        );

        System.out.println("FOUND USER: " + user.getUsername());
        System.out.println("ROLE: " + user.getRole());
        System.out.println("PASSWORD: " + user.getPassword());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(
                        new SimpleGrantedAuthority(
                                user.getRole().name()
                        )
                )
        );
    }
}
