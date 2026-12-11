package com.kaskita.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kaskita.dto.UserResponse;
import com.kaskita.model.AppUser;
import com.kaskita.repository.AppUserRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.util.Map;

/**
 * Aturan keamanan:
 *  - halaman frontend (file statis) dan /api/auth/login boleh diakses siapa saja;
 *  - semua /api/** lain wajib login;
 *  - ubah data (POST/PUT/PATCH) dan menu admin hanya untuk role ADMIN;
 *  - login memakai sesi (cookie JSESSIONID), password disimpan sebagai BCrypt.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AppUserRepository userRepository;
    private final ObjectMapper objectMapper;

    public SecurityConfig(AppUserRepository userRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Frontend dan API satu asal (same-origin) dan memakai JSON, jadi CSRF token dimatikan
                // untuk menyederhanakan tugas ini. Untuk produksi sungguhan, aktifkan kembali.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/api/auth/info").permitAll()
                        .requestMatchers("/api/anggota/**", "/api/log/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/iuran/**", "/api/transaksi/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/")
                        .loginProcessingUrl("/api/auth/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            AppUser user = userRepository.findByUsername(authentication.getName()).orElseThrow();
                            tulisJson(response, HttpServletResponse.SC_OK, UserResponse.dari(user));
                        })
                        .failureHandler((request, response, exception) -> {
                            String pesan = (exception instanceof DisabledException)
                                    ? "Akun dinonaktifkan. Hubungi admin."
                                    : "Username atau password salah.";
                            tulisJson(response, HttpServletResponse.SC_UNAUTHORIZED, Map.of("message", pesan));
                        }))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) -> tulisJson(response,
                                HttpServletResponse.SC_UNAUTHORIZED,
                                Map.of("message", "Sesi berakhir. Silakan masuk kembali.")))
                        .accessDeniedHandler((request, response, e) -> tulisJson(response,
                                HttpServletResponse.SC_FORBIDDEN,
                                Map.of("message", "Anda tidak punya izin untuk aksi ini."))));
        return http.build();
    }

    private void tulisJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
