package cn.edu.cuc.airenpy.service;

import java.util.Map;

public interface AuthService {
    Map<String, Object> login(String username, String password);
    Map<String, Object> register(String username, String password, String displayName, String email);
    Map<String, Object> getCurrentUser(String token);
    Map<String, Object> getCurrentUserById(Long userId);
}
