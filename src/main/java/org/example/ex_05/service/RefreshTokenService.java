package org.example.ex_05.service;

import lombok.RequiredArgsConstructor;
import org.example.ex_05.model.RefreshToken;
import org.example.ex_05.model.User;
import org.example.ex_05.repository.RefreshTokenRepository;
import org.example.ex_05.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(TimeUnit.DAYS.toMillis(7)))
                .revoked(false)
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

     @Transactional
     public String refreshAccessToken(String requestRefreshToken) {
         RefreshToken token = refreshTokenRepository.findByToken(requestRefreshToken)
                 .orElseThrow(() -> new RuntimeException("Refresh Token không tồn tại trong hệ thống."));

         if (token.isRevoked()) {
             throw new RuntimeException("Refresh Token này đã bị thu hồi (Revoked). Hành động đáng ngờ!");
         }

         if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
             throw new RuntimeException("Refresh Token đã hết hạn. Vui lòng đăng nhập lại.");
         }

         return tokenService.generateAccessToken(token.getUser().getEmail());
     }

    @Transactional
    public void revokeAll(Long userId) {
        refreshTokenRepository.revokeAllUserTokens(userId);
    }
}
