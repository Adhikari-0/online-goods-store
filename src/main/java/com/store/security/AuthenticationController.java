package com.store.security;

import com.store.security.dto.LoginRequest;
import com.store.security.dto.LoginResponse;
import com.store.security.dto.RegisterRequest;
import com.store.user.User;
import com.store.user.UserService;
import com.store.user.dto.CreateUserRequest;
import com.store.user.dto.UserResponse;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthenticationController(AuthenticationManager authenticationManager,
                                    CustomUserDetailsService userDetailsService,
                                    JwtService jwtService,
                                    UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

        // record login timestamp
        userService.recordLogin(principal.getId());

        // Load the full User entity so we can populate fullName + phone
        User user = userService.getEntityById(principal.getId());

        String access = jwtService.generateAccessToken(principal);
        String refresh = jwtService.generateRefreshToken(principal);

        return ResponseEntity.ok(new LoginResponse(
                access,
                refresh,
                "Bearer",
                900_000L,
                new LoginResponse.UserSummary(
                        principal.getId(),
                        principal.getUsername(),
                        user.getFullName(),
                        user.getPhone(),
                        principal.getRoles(),
                        principal.getPermissions()
                )
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = userService.create(
                new CreateUserRequest(request.email(), request.password(), request.fullName(), request.phone()));
        return ResponseEntity.ok(created);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestParam String refreshToken) {
        if (!jwtService.isValid(refreshToken) || !"refresh".equals(jwtService.extractTokenType(refreshToken))) {
            return ResponseEntity.status(401).build();
        }

        String email = jwtService.extractEmail(refreshToken);
        CustomUserDetails principal = (CustomUserDetails) userDetailsService.loadUserByUsername(email);

        User user = userService.getEntityById(principal.getId());

        String newAccess = jwtService.generateAccessToken(principal);
        String newRefresh = jwtService.generateRefreshToken(principal);

        return ResponseEntity.ok(new LoginResponse(
                newAccess,
                newRefresh,
                "Bearer",
                900_000L,
                new LoginResponse.UserSummary(
                        principal.getId(),
                        principal.getUsername(),
                        user.getFullName(),
                        user.getPhone(),
                        principal.getRoles(),
                        principal.getPermissions()
                )
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<LoginResponse.UserSummary> me(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        User user = userService.getEntityById(principal.getId());

        return ResponseEntity.ok(new LoginResponse.UserSummary(
                principal.getId(),
                principal.getUsername(),
                user.getFullName(),
                user.getPhone(),
                principal.getRoles(),
                principal.getPermissions()
        ));
    }
}