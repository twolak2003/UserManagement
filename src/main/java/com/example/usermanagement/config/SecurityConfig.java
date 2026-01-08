package com.example.usermanagement.config;

import com.example.usermanagement.service.CustomUserDetailsService;
import com.example.usermanagement.util.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Add this constructor for debugging purposes
    public SecurityConfig() {
        System.out.println("DEBUG: SecurityConfig is being loaded into the Spring context!");
    }


    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/register", "/api/auth/login").permitAll()
                        .anyRequest().authenticated()
                )
                .userDetailsService(customUserDetailsService)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        //working code below
        /**http
                // Configure authorization rules
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                // Allow anyone to access the registration endpoint (POST)
                                .requestMatchers("/api/users/register").permitAll()
                                // Allow anyone to access the get all users endpoint (GET)
                                .requestMatchers("/api/users").permitAll()
                                // Require authentication for any other request
                                .anyRequest().authenticated()
                )
                // Disable CSRF protection for API calls as we aren't using session-based authentication here
                .csrf(AbstractHttpConfigurer::disable);
        // If you wanted basic HTTP auth for all *other* calls, you might add:
        // .httpBasic(Customizer.withDefaults());
        **/
        return http.build();
    }
}
