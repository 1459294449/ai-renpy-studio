package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员用户管理接口
 * 所有接口仅允许 ADMIN 角色访问，普通用户访问返回 403。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 校验当前请求是否为管理员，不是则返回错误响应，是则返回 null。
     */
    private ResponseEntity<?> checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!User.Role.ADMIN.name().equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "无权限，仅管理员可访问"));
        }
        return null;
    }

    /**
     * 构造对外返回的用户数据（隐藏密码）。
     */
    private Map<String, Object> toPayload(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("role", user.getRole() == null ? null : user.getRole().name());
        map.put("status", user.getStatus() == null ? null : user.getStatus().name());
        map.put("avatar", user.getAvatar());
        map.put("lastLoginTime", user.getLastLoginTime());
        map.put("createTime", user.getCreateTime());
        map.put("updateTime", user.getUpdateTime());
        return map;
    }

    @GetMapping
    public ResponseEntity<?> listUsers(HttpServletRequest request) {
        ResponseEntity<?> denied = checkAdmin(request);
        if (denied != null) return denied;

        List<Map<String, Object>> users = userService.findAll().stream()
                .map(this::toPayload)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id, HttpServletRequest request) {
        ResponseEntity<?> denied = checkAdmin(request);
        if (denied != null) return denied;

        User user = userService.findById(id);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "用户不存在"));
        }
        return ResponseEntity.ok(toPayload(user));
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> body, HttpServletRequest request) {
        ResponseEntity<?> denied = checkAdmin(request);
        if (denied != null) return denied;

        String username = body.get("username");
        String password = body.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.status(400).body(Map.of("error", "用户名和密码不能为空"));
        }
        if (userService.findByUsername(username) != null) {
            return ResponseEntity.status(400).body(Map.of("error", "用户名已存在"));
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(body.get("realName"));
        user.setEmail(body.get("email"));
        user.setPhone(body.get("phone"));
        user.setRole(parseRole(body.get("role")));
        user.setStatus(parseStatus(body.get("status")));

        User saved = userService.create(user);
        return ResponseEntity.ok(toPayload(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> body,
                                        HttpServletRequest request) {
        ResponseEntity<?> denied = checkAdmin(request);
        if (denied != null) return denied;

        User existing = userService.findById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "用户不存在"));
        }

        // 用户名修改时检查唯一性
        String username = body.get("username");
        if (username != null && !username.isBlank() && !username.equals(existing.getUsername())) {
            if (userService.findByUsername(username) != null) {
                return ResponseEntity.status(400).body(Map.of("error", "用户名已存在"));
            }
            existing.setUsername(username);
        }

        if (body.containsKey("realName")) existing.setRealName(body.get("realName"));
        if (body.containsKey("email")) existing.setEmail(body.get("email"));
        if (body.containsKey("phone")) existing.setPhone(body.get("phone"));
        if (body.get("role") != null) existing.setRole(parseRole(body.get("role")));
        if (body.get("status") != null) existing.setStatus(parseStatus(body.get("status")));

        // 仅当传入非空密码时才更新密码
        String password = body.get("password");
        if (password != null && !password.isBlank()) {
            existing.setPassword(password);
        }

        existing.setUpdateTime(LocalDateTime.now());
        User updated = userService.update(id, existing);
        return ResponseEntity.ok(toPayload(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        ResponseEntity<?> denied = checkAdmin(request);
        if (denied != null) return denied;

        User existing = userService.findById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "用户不存在"));
        }

        Long currentUserId = (Long) request.getAttribute("userId");
        if (id.equals(currentUserId)) {
            return ResponseEntity.status(400).body(Map.of("error", "不能删除当前登录的账号"));
        }

        userService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    private User.Role parseRole(String role) {
        if (role == null || role.isBlank()) {
            return User.Role.CUSTOMER;
        }
        try {
            return User.Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return User.Role.CUSTOMER;
        }
    }

    private User.Status parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return User.Status.ACTIVE;
        }
        try {
            return User.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return User.Status.ACTIVE;
        }
    }
}
