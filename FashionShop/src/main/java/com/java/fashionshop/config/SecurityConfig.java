package com.java.fashionshop.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.java.fashionshop.component.JwtFilter;
import com.java.fashionshop.services.CustomOAuth2UserService;
import com.java.fashionshop.services.CustomUserDetailsService;

    @Configuration
    @EnableWebSecurity
    @EnableMethodSecurity
    public class SecurityConfig {

        private final JwtFilter jwtRequestFilter;
        private final CustomUserDetailsService customUserDetailsService;

        public SecurityConfig(JwtFilter jwtRequestFilter,
                CustomUserDetailsService customUserDetailsService) {
            this.jwtRequestFilter = jwtRequestFilter;
            this.customUserDetailsService = customUserDetailsService;
        }

        // ✅ Inject CustomOAuth2UserService qua tham số method để tránh circular dependency
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomOAuth2UserService customOAuth2UserService) throws Exception {
            http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // ===== PUBLIC ENDPOINTS =====
                        .requestMatchers(
                                "/",
                                "/api/login",
                                "/css/**",
                                "/js/**",
                                "/api/forgot-password",
                                "/api/verify-otp",
                                "/api/reset-password",
                                "/api/register/**",
                                "/api/public/**",
                                "/images/**",
                                "/videos/**",
                                "/api/payment/payos/**"
                            ).permitAll()
                        
                        // ===== SUPER_ADMIN ONLY =====
                        .requestMatchers("/api/admin/system/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/admin/users/create-admin").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/admin/users/*/role").hasRole("SUPER_ADMIN")
                        
                        // ===== SUPER_ADMIN + ADMIN =====
                        .requestMatchers("/api/admin/dashboard/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/products/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/orders/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/categories/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/promotions/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/discounts/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/inventory/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/colors/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/sizes/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/reviews/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/api/admin/flash-sales/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        
                        // ===== USER MANAGEMENT =====
                        .requestMatchers("/api/admin/users/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
                        
                        // ===== USER ENDPOINTS =====
                        .requestMatchers("/api/user/**").hasAnyRole("SUPER_ADMIN", "ADMIN", "USER")
                        
                        // ===== DEFAULT =====
                        .anyRequest().authenticated()
                )
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());

            http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
            return http.getSharedObject(AuthenticationManagerBuilder.class)
                       .authenticationProvider(daoAuthenticationProvider())
                       .build();
        }

        @Bean
        public DaoAuthenticationProvider daoAuthenticationProvider() {
            DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
            provider.setUserDetailsService(customUserDetailsService);
            provider.setPasswordEncoder(passwordEncoder());
            return provider;
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
            config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization"));
            config.setAllowCredentials(true);

            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/**", config);
            return source;
        }
    }
