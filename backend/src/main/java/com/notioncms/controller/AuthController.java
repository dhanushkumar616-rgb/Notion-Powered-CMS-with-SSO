package com.notioncms.controller;

import com.notioncms.dto.UserDto;
import com.notioncms.model.Role;
import com.notioncms.model.User;
import com.notioncms.repository.UserRepository;
import com.notioncms.security.JwtTokenProvider;
import com.notioncms.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;

    public AuthController(UserRepository userRepository, JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDto dto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .pictureUrl(user.getPictureUrl())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/providers")
    public ResponseEntity<?> getOAuthProviders() {
        Map<String, String> providers = new HashMap<>();
        providers.put("google", "/oauth2/authorize/google");
        providers.put("github", "/oauth2/authorize/github");
        return ResponseEntity.ok(providers);
    }

    @PostMapping("/dev-login")
    public ResponseEntity<?> devLogin(@RequestBody(required = false) Map<String, String> request) {
        String roleStr = (request != null && request.containsKey("role")) ? request.get("role") : "ADMIN";
        Role role;
        try {
            role = Role.valueOf(roleStr.toUpperCase());
        } catch (Exception e) {
            role = Role.VIEWER;
        }

        String email = "dev-" + role.name().toLowerCase() + "@notioncms.local";
        String name = "Dev " + role.name().charAt(0) + role.name().substring(1).toLowerCase();

        Optional<User> existingUser = userRepository.findByEmail(email);
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
            user.setRole(role);
            user.setLastLogin(LocalDateTime.now());
        } else {
            user = User.builder()
                    .email(email)
                    .name(name)
                    .pictureUrl("https://api.dicebear.com/7.x/bottts/svg?seed=" + role.name())
                    .providerId("dev-" + role.name().toLowerCase())
                    .provider("local")
                    .role(role)
                    .build();
        }

        userRepository.save(user);

        String token = tokenProvider.generateTokenFromUserId(
                user.getId(), user.getEmail(), user.getName(), user.getRole().name()
        );

        UserDto userDto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .pictureUrl(user.getPictureUrl())
                .role(user.getRole())
                .build();

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", userDto);

        return ResponseEntity.ok(response);
    }
}
