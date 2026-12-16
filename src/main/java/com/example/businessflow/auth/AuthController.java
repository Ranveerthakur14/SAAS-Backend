package com.example.businessflow.auth;




import com.example.businessflow.auth.dto.LoginRequest;
import com.example.businessflow.auth.dto.MeResponse;
import com.example.businessflow.auth.dto.RegisterRequest;
import com.example.businessflow.auth.dto.TokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Map.of("message", "Registered successfully");
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return authService.login(request, http.getRemoteAddr());
    }

    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {

        return authService.me(
                Long.valueOf(authentication.getPrincipal().toString())
        );
        //return authService.me((Long) authentication.getPrincipal());
    }
}

