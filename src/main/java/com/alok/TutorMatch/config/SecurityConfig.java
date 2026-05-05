package com.alok.TutorMatch.config;


import com.alok.TutorMatch.security.JwtAuthenticationEntryPoint;
import com.alok.TutorMatch.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints (no auth required)
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/payment/verify").permitAll()  // Razorpay webhook callback
                        .requestMatchers("/api/dashboard/**").authenticated()
                        // Subject endpoints - any authenticated user can view
                        .requestMatchers("/api/subjects/**").authenticated()

                        // Student endpoints
                        .requestMatchers("/api/student/profile").hasAuthority("STUDENT")
                        .requestMatchers("/api/student/all").hasAnyAuthority("TEACHER", "ADMIN")
                        .requestMatchers("/api/student/search/**").hasAnyAuthority("TEACHER", "ADMIN")
                        .requestMatchers("/api/student/unlock").hasAuthority("TEACHER")
                        .requestMatchers("/api/student/**").hasAnyAuthority("TEACHER", "STUDENT", "ADMIN")

                        // Teacher endpoints
                        .requestMatchers("/api/teacher/profile").hasAuthority("TEACHER")
                        .requestMatchers("/api/teacher/all").hasAnyAuthority("STUDENT", "ADMIN")
                        .requestMatchers("/api/teacher/search/**").hasAnyAuthority("STUDENT", "ADMIN")
                        .requestMatchers("/api/teacher/**").hasAnyAuthority("STUDENT", "TEACHER", "ADMIN")

                        // Coin endpoints
                        .requestMatchers("/api/coins/**").hasAuthority("TEACHER")

                        // Payment endpoints
                        .requestMatchers("/api/payment/create-order").hasAuthority("TEACHER")
                        .requestMatchers("/api/payment/history").hasAuthority("TEACHER")
                        .requestMatchers("/api/payment/**").hasAuthority("TEACHER")

                        // Admin endpoints
                        .requestMatchers("/api/admin/**").hasAuthority("ADMIN")

                        // All other requests need authentication
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new JwtAuthenticationEntryPoint()));

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}