package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.repository.ProjectRepository;
import cn.edu.cuc.airenpy.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Override
    public List<Project> findAllForUser(Long userId, String userRole) {
        if (User.Role.ADMIN.name().equals(userRole)) {
            return projectRepository.findAll();
        }
        return projectRepository.findByOwnerId(userId);
    }

    @Override
    public Project findById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    @Override
    public Project findByIdForUser(Long id, Long userId, String role) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("项目不存在"));
        // 管理员可以访问所有项目，普通用户只能访问自己的
        if (!"ADMIN".equals(role) && !project.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权访问该项目");
        }
        return project;
    }

    @Override
    public Project createForUser(Long userId, Project project) {
        project.setOwnerId(userId);
        return projectRepository.save(project);
    }

    @Override
    public Project update(Long id, Project project) {
        Project existing = findById(id);
        if (existing == null) {
            throw new RuntimeException("项目不存在");
        }
        if (project.getName() != null && !project.getName().isBlank()) {
            existing.setName(project.getName());
        }
        if (project.getDescription() != null) {
            existing.setDescription(project.getDescription());
        }
        if (project.getSettingText() != null) {
            existing.setSettingText(project.getSettingText());
        }
        if (project.getCoverImage() != null) {
            existing.setCoverImage(project.getCoverImage());
        }
        if (project.getArtStyle() != null) {
            existing.setArtStyle(project.getArtStyle());
        }
        if (project.getNarrativeStyle() != null) {
            existing.setNarrativeStyle(project.getNarrativeStyle());
        }
        return projectRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        projectRepository.deleteById(id);
    }
}
