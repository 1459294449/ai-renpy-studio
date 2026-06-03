package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.User;

import java.util.List;

public interface UserService {
    User findById(Long id);
    User findByUsername(String username);
    List<User> findAll();
    User create(User user);
    User update(Long id, User user);
    void delete(Long id);
}
