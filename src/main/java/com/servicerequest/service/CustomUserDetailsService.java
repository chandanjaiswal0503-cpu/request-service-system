package com.servicerequest.service;

import com.servicerequest.model.User;
import com.servicerequest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

/**
 * Spring Security integration: loads a User from MongoDB by username.
 *
 * Spring Security calls this service during every login attempt.
 * It converts our {@link User} document into a Spring Security
 * {@link UserDetails} object (with roles → GrantedAuthority).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Look up the user in MongoDB. Throws UsernameNotFoundException
     * if the user doesn't exist — Spring Security maps this to a
     * "Bad credentials" login error automatically.
     *
     * @param username the username submitted via the login form
     * @return Spring Security UserDetails populated from MongoDB
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Find user in MongoDB
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No user found with username: " + username));

        // Convert List<String> roles → List<SimpleGrantedAuthority>
        var authorities = user.getRoles()
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        // Return a Spring Security User object (username, hashed-password, authorities)
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isActive(),   // enabled
                true,              // accountNonExpired
                true,              // credentialsNonExpired
                true,              // accountNonLocked
                authorities
        );
    }
}
