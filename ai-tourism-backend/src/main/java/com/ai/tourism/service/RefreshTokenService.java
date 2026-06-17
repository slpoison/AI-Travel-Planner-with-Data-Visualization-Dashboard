package com.ai.tourism.service;

import com.ai.tourism.entity.RefreshToken;
import com.ai.tourism.mapper.RefreshTokenMapper;
import com.ai.tourism.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenMapper refreshTokenMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpiration;

    @Transactional
    public String createRefreshToken(Long userId, String username) {
        deleteExistingTokens(userId);

        String token = UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setUsername(username);
        refreshToken.setToken(token);
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(refreshExpiration / 1000));
        refreshToken.setCreatedAt(LocalDateTime.now());

        refreshTokenMapper.insert(refreshToken);

        return token;
    }

    public String refreshAccessToken(String refreshToken) {
        RefreshToken tokenEntity = findByToken(refreshToken);
        if (tokenEntity == null) {
            return null;
        }

        if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            deleteToken(refreshToken);
            return null;
        }

        String newAccessToken = jwtUtil.generateToken(tokenEntity.getUserId(), tokenEntity.getUsername());

        return newAccessToken;
    }

    public RefreshToken findByToken(String token) {
        return refreshTokenMapper.selectOne(
            new QueryWrapper<RefreshToken>()
                .eq("token", token)
        );
    }

    @Transactional
    public void deleteToken(String token) {
        refreshTokenMapper.delete(
            new QueryWrapper<RefreshToken>()
                .eq("token", token)
        );
    }

    @Transactional
    public void deleteExistingTokens(Long userId) {
        refreshTokenMapper.delete(
            new QueryWrapper<RefreshToken>()
                .eq("user_id", userId)
        );
    }

    public boolean validateRefreshToken(String token) {
        RefreshToken tokenEntity = findByToken(token);
        if (tokenEntity == null) {
            return false;
        }
        return tokenEntity.getExpiresAt().isAfter(LocalDateTime.now());
    }

    public Long getRefreshExpiration() {
        return refreshExpiration;
    }
}