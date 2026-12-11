package com.kaskita.controller;

import com.kaskita.config.KasKitaProperties;
import com.kaskita.dto.UserResponse;
import com.kaskita.exception.ResourceNotFoundException;
import com.kaskita.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Login dan logout ditangani Spring Security; di sini hanya info akun dan info publik halaman login. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final KasKitaProperties props;

    public AuthController(AppUserRepository userRepository, KasKitaProperties props) {
        this.userRepository = userRepository;
        this.props = props;
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .map(UserResponse::dari)
                .orElseThrow(() -> new ResourceNotFoundException("Akun tidak ditemukan."));
    }

    /** Info publik untuk halaman login (termasuk akun demo bila mode demo menyala). */
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> hasil = new LinkedHashMap<>();
        hasil.put("appName", "KasKita");
        hasil.put("demoMode", props.isDemoMode());
        if (props.isDemoMode()) {
            hasil.put("demoAccounts", List.of(
                    Map.of("role", "ADMIN", "username", props.getAdminUsername(), "password", props.getAdminPassword()),
                    Map.of("role", "ANGGOTA", "username", props.getDemoMemberUsername(), "password", props.getDemoMemberPassword())));
        }
        return hasil;
    }
}
