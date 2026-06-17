package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.User;
import com.ai.tourism.service.AuthService;
import com.ai.tourism.service.LogService;
import com.ai.tourism.service.RefreshTokenService;
import com.ai.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LogService logService;

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            String email = request.get("email");
            String phone = request.get("phone");

            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }

            Map<String, Object> result = authService.register(username, password, email, phone);

            logService.logOperation(
                (Long) result.get("userId"),
                username,
                "用户注册",
                "POST /api/auth/register",
                "{\"username\":\"" + username + "\"}",
                getClientIp(httpRequest),
                "SUCCESS"
            );

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }

            Map<String, Object> result = authService.login(username, password);

            String refreshToken = refreshTokenService.createRefreshToken(
                (Long) result.get("userId"),
                username
            );
            result.put("refreshToken", refreshToken);
            result.put("refreshExpiration", refreshTokenService.getRefreshExpiration());

            logService.logOperation(
                (Long) result.get("userId"),
                username,
                "用户登录",
                "POST /api/auth/login",
                "{\"username\":\"" + username + "\"}",
                getClientIp(httpRequest),
                "SUCCESS"
            );

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public Result<Map<String, Object>> refresh(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return Result.error("刷新令牌不能为空");
            }

            if (!refreshTokenService.validateRefreshToken(refreshToken)) {
                return Result.error("刷新令牌无效或已过期");
            }

            String newAccessToken = refreshTokenService.refreshAccessToken(refreshToken);
            if (newAccessToken == null) {
                return Result.error("令牌刷新失败");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("token", newAccessToken);
            result.put("refreshToken", refreshToken);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/forgot-password")
    public Result<?> forgotPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isEmpty()) {
                return Result.error("邮箱不能为空");
            }

            authService.sendPasswordResetEmail(email);

            return Result.success("密码重置链接已发送到邮箱");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public Result<?> resetPassword(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");
            String newPassword = request.get("newPassword");

            if (token == null || newPassword == null) {
                return Result.error("令牌和新密码不能为空");
            }

            authService.resetPassword(token, newPassword);

            return Result.success("密码重置成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/profile")
    public Result<?> getProfile(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = authService.getUserById(userId);

            if (user == null) {
                return Result.error("用户不存在");
            }

            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            profile.put("phone", user.getPhone());
            profile.put("avatar", user.getAvatar());
            profile.put("role", user.getRole());
            profile.put("createdAt", user.getCreatedAt());

            return Result.success(profile);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestHeader("Authorization") String authorization,
                                  @RequestBody Map<String, String> request,
                                  HttpServletRequest httpRequest) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);

            String nickname = request.get("nickname");
            String email = request.get("email");
            String phone = request.get("phone");
            String avatar = request.get("avatar");

            authService.updateUserProfile(userId, nickname, email, phone, avatar);

            logService.logOperation(
                userId,
                jwtUtil.getUsernameFromToken(token),
                "更新个人资料",
                "PUT /api/auth/profile",
                request.toString(),
                getClientIp(httpRequest),
                "SUCCESS"
            );

            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<?> changePassword(@RequestHeader("Authorization") String authorization,
                                    @RequestBody Map<String, String> request,
                                    HttpServletRequest httpRequest) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);

            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                return Result.error("旧密码和新密码不能为空");
            }

            authService.changePassword(userId, oldPassword, newPassword);

            logService.logOperation(
                userId,
                jwtUtil.getUsernameFromToken(token),
                "修改密码",
                "PUT /api/auth/password",
                "{\"userId\":" + userId + "}",
                getClientIp(httpRequest),
                "SUCCESS"
            );

            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}