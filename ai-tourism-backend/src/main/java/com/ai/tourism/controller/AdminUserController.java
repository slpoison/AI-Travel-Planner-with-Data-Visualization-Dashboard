package com.ai.tourism.controller;

import com.ai.tourism.common.Result;
import com.ai.tourism.entity.User;
import com.ai.tourism.mapper.UserMapper;
import com.ai.tourism.service.AuthService;
import com.ai.tourism.service.LogService;
import com.ai.tourism.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LogService logService;

    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        try {
            List<User> users = userMapper.selectList(null);
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/users/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        try {
            User user = userMapper.selectById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/users/{id}/reset-password")
    public Result<?> resetPassword(@PathVariable Long id,
                                   @RequestBody java.util.Map<String, String> request,
                                   HttpServletRequest httpRequest) {
        try {
            String newPassword = request.get("newPassword");
            if (newPassword == null || newPassword.isEmpty()) {
                return Result.error("新密码不能为空");
            }

            String adminToken = httpRequest.getHeader("Authorization");
            if (adminToken != null && adminToken.startsWith("Bearer ")) {
                String token = adminToken.replace("Bearer ", "");
                String username = jwtUtil.getUsernameFromToken(token);
                logService.logOperation(
                    jwtUtil.getUserIdFromToken(token),
                    username,
                    "重置用户密码",
                    "POST /api/admin/users/" + id + "/reset-password",
                    "{\"userId\":" + id + "}",
                    getClientIp(httpRequest),
                    "SUCCESS"
                );
            }

            boolean success = authService.resetUserPassword(id, newPassword);
            if (success) {
                return Result.success("密码重置成功");
            } else {
                return Result.error("密码重置失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/users/{id}")
    public Result<?> deleteUser(@PathVariable Long id,
                               HttpServletRequest httpRequest) {
        try {
            String adminToken = httpRequest.getHeader("Authorization");
            if (adminToken != null && adminToken.startsWith("Bearer ")) {
                String token = adminToken.replace("Bearer ", "");
                String username = jwtUtil.getUsernameFromToken(token);
                logService.logOperation(
                    jwtUtil.getUserIdFromToken(token),
                    username,
                    "删除用户",
                    "DELETE /api/admin/users/" + id,
                    "{\"userId\":" + id + "}",
                    getClientIp(httpRequest),
                    "SUCCESS"
                );
            }

            boolean success = authService.deleteUser(id);
            if (success) {
                return Result.success("用户删除成功");
            } else {
                return Result.error("用户删除失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/users/{id}/enable")
    public Result<?> enableUser(@PathVariable Long id) {
        try {
            boolean success = authService.enableUser(id);
            if (success) {
                return Result.success("用户启用成功");
            } else {
                return Result.error("用户启用失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/users/{id}/disable")
    public Result<?> disableUser(@PathVariable Long id) {
        try {
            boolean success = authService.disableUser(id);
            if (success) {
                return Result.success("用户禁用成功");
            } else {
                return Result.error("用户禁用失败");
            }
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