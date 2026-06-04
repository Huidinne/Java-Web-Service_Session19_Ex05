package org.example.ex_05.controller;

import lombok.RequiredArgsConstructor;
import org.example.ex_05.model.RefreshToken;
import org.example.ex_05.model.User;
import org.example.ex_05.repository.UserRepository;
import org.example.ex_05.service.RefreshTokenService;
import org.example.ex_05.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService refreshTokenService;
    private final TokenService tokenService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        User user = userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(User.builder().email(email).password("123456").role("EMPLOYEE").build())
        );

        String accessToken = tokenService.generateAccessToken(user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return ResponseEntity.ok(Map.of("accessToken", accessToken, "refreshToken", refreshToken.getToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {
        try {
            String newAccessToken = refreshTokenService.refreshAccessToken(request.get("refreshToken"));
            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized", "message", e.getMessage()));
        }
    }

     @PostMapping("/panic-button")
     public ResponseEntity<?> panicButton(@RequestBody Map<String, String> request) {
         Long userId = Long.parseLong(request.get("userId"));
         refreshTokenService.revokeAll(userId);
         return ResponseEntity.ok(Map.of("message", "Đã kích hoạt Panic Button. Toàn bộ phiên làm việc đã bị hủy."));
     }
}
