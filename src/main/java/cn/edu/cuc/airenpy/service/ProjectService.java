package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Project;

import java.util.List;

public interface ProjectService {
    List<Project> findAllForUser(Long userId, String userRole);
    Project findById(Long id);
    Project findByIdForUser(Long id, Long userId, String role);
    Project createForUser(Long userId, Project project);
    Project update(Long id, Project project);
    void delete(Long id);
}
