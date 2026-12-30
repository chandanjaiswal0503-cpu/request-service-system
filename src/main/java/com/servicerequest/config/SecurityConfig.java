package com.servicerequest.config;

import com.servicerequest.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security Configuration.
 *
 * Defines:
 *   - Password encoder (BCrypt)
 *   - Authentication provider (loads users from MongoDB via CustomUserDetailsService)
 *   - HTTP security rules: which URLs require which roles
 *   - Form login and logout configuration
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // ==================== Password Encoder ====================

    /**
     * BCryptPasswordEncoder — industry-standard one-way hashing with salt.
     * Strength 12 is the recommended balance of security vs. performance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ==================== Authentication Provider ====================

    /**
     * Wires our custom UserDetailsService + BCrypt encoder into Spring Security's
     * authentication pipeline (DAO = Data Access Object pattern).
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Expose AuthenticationManager as a bean (needed by AuthController
     * for programmatic authentication if required).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    // ==================== HTTP Security Filter Chain ====================

    /**
     * Defines URL-level authorization rules, form login, and logout.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Register our custom authentication provider
            .authenticationProvider(authenticationProvider())

            // ---- CSRF Configuration for APIs ----
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))

            // ---- URL Authorization Rules ----
            .authorizeHttpRequests(auth -> auth
                // Public pages: login, register, static assets, HTML dashboards (shell handles auth)
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**",
                                 "/index.html", "/user-dashboard.html", "/admin-dashboard.html").permitAll()
                // Public API auth routes
                .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                // Admin API routes
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // User API routes
                .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                // Authenticated API auth routes (like me, logout)
                .requestMatchers("/api/auth/**").authenticated()
                // Admin-only Thymeleaf routes
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // User Thymeleaf routes
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                // All other requests require authentication
                .anyRequest().authenticated()
            )

            // ---- Exception Handling for APIs ----
            .exceptionHandling(exception -> exception
                .defaultAuthenticationEntryPointFor(
                    (request, response, authException) -> {
                        response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\": \"Unauthorized. Please login.\"}");
                    },
                    new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/api/**")
                )
            )

            // ---- Form Login Configuration ----
            .formLogin(form -> form
                .loginPage("/login")                    // Custom login page URL
                .loginProcessingUrl("/login")           // POST target (handled by Spring Security)
                .usernameParameter("username")
                .passwordParameter("password")
                // Redirect based on role after successful login
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    response.sendRedirect(isAdmin ? "/admin/dashboard" : "/user/dashboard");
                })
                .failureUrl("/login?error=true")        // Redirect back with ?error on failure
                .permitAll()
            )

            // ---- Logout Configuration ----
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true") // Show "logged out" message
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
