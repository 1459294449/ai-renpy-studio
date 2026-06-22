package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.config.JwtUtil;
import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.service.AuthService;
import cn.edu.cuc.airenpy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserService userService;

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = userService.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = JwtUtil.generateToken(user.getId(), user.getRole().name());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserPayload(user));
        return result;
    }

    @Override
    public Map<String, Object> register(String username, String password, String displayName, String email) {
        if (userService.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(displayName);
        user.setEmail(email);
        user.setRole(User.Role.CUSTOMER);

        User saved = userService.create(user);

        String token = JwtUtil.generateToken(saved.getId(), saved.getRole().name());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserPayload(saved));
        return result;
    }

    @Override
    public Map<String, Object> getCurrentUser(String token) {
        Long userId = JwtUtil.getUserId(token);
        return getCurrentUserById(userId);
    }

    @Override
    public Map<String, Object> getCurrentUserById(Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("displayName", getDisplayName(user));
        result.put("role", getRoleName(user));
        return result;
    }

    private Map<String, Object> buildUserPayload(User user) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", user.getId());
        payload.put("username", user.getUsername());
        payload.put("displayName", getDisplayName(user));
        payload.put("role", getRoleName(user));
        return payload;
    }

    private String getDisplayName(User user) {
        if (user.getRealName() == null || user.getRealName().isBlank()) {
            return user.getUsername();
        }
        return user.getRealName();
    }

    private String getRoleName(User user) {
        return user.getRole() == null ? User.Role.CUSTOMER.name() : user.getRole().name();
    }
}
