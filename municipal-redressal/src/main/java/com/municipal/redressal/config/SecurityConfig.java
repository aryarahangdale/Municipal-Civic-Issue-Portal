package com.municipal.redressal.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.Cookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final JwtUtil jwtUtil;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, JwtUtil jwtUtil) {
        this.jwtFilter = jwtFilter;
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {
        http
        .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/login", "/register", "/api/auth/**", "/css/**", "/images/**", "/uploads/**").permitAll()
                .requestMatchers("/citizen/**").hasRole("CITIZEN")
                .requestMatchers("/supervisor/**").hasRole("SUPERVISOR")
                .requestMatchers("/engineer/**").hasRole("ENGINEER")
                .requestMatchers("/api/**").hasRole("SUPERVISOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    String actualRole = authentication.getAuthorities().iterator().next().getAuthority();
                    String selectedRole = request.getParameter("selectedRole");
                    if (selectedRole != null && !selectedRole.isBlank() && !actualRole.equals("ROLE_" + selectedRole)) {
                        response.sendRedirect("/login?error");
                        return;
                    }

                    String jwt = jwtUtil.generateToken(authentication.getName(), actualRole);
                    Cookie cookie = new Cookie("JWT_TOKEN", jwt);
                    cookie.setHttpOnly(true);
                    cookie.setPath("/");
                    cookie.setMaxAge(86400);
                    response.addCookie(cookie);
                    response.sendRedirect("/");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessHandler((request, response, authentication) -> {
                    Cookie cookie = new Cookie("JWT_TOKEN", "");
                    cookie.setHttpOnly(true);
                    cookie.setPath("/");
                    cookie.setMaxAge(0);
                    response.addCookie(cookie);
                    response.sendRedirect("/login?logout");
                })
                .permitAll()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}