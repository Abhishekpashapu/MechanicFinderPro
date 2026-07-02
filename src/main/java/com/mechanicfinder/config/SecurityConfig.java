package com.mechanicfinder.config;

import com.mechanicfinder.security.JwtAuthenticationFilter;
import com.mechanicfinder.security.CustomUserDetailsService;
import com.mechanicfinder.security.SecurityConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Invalid or missing JWT token\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"You do not have permission to access this resource\"}");
                        }))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints — pages (auth handled by JS)
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/index.html").permitAll()
                        .requestMatchers("/dashboard").permitAll()
                        .requestMatchers("/mechanic/**").permitAll()
                        .requestMatchers("/admin").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/mechanics/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/bike/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/car/**").permitAll()
                        .requestMatchers("/api/maps/**").permitAll()
                        .requestMatchers("/api/ai/suggestions").permitAll()
                        .requestMatchers("/api/ai/cost-estimate").permitAll()
                        .requestMatchers("/api/ai/time-estimate").permitAll()
                        .requestMatchers("/api/ai/mechanic-recommendations").permitAll()
                        .requestMatchers("/api/uploads/**").permitAll()
                        .requestMatchers("/ws/**").permitAll()
                        // Authenticated endpoints
                        .requestMatchers(HttpMethod.POST, "/api/ai/recommend").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/mechanics/*/reviews/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/mechanics/*/reviews").authenticated()
                        .requestMatchers("/api/bookings/**").authenticated()
                        .requestMatchers("/api/notifications/**").authenticated()
                        .requestMatchers("/api/profile/**").authenticated()
                        .requestMatchers("/api/profile/vehicles/**").authenticated()
                        .requestMatchers("/api/profile/favorites/**").authenticated()
                        .requestMatchers("/api/profile/settings/**").authenticated()
                        .requestMatchers("/api/payments/**").authenticated()
                        // Admin only
                        .requestMatchers(HttpMethod.POST, "/api/mechanics").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/mechanics/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/mechanics/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .userDetailsService(customUserDetailsService)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // For H2 console (dev only)
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
