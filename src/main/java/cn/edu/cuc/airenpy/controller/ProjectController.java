package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public ResponseEntity<?> getProjects(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String userRole = (String) request.getAttribute("role");
        return ResponseEntity.ok(projectService.findAllForUser(userId, userRole));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        Project project = projectService.findByIdForUser(id, userId, role);
        return ResponseEntity.ok(project);
    }

    @PostMapping
    public ResponseEntity<?> createProject(HttpServletRequest request,
                                          @RequestBody Project project) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(projectService.createForUser(userId, project));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody Project project,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(id, userId, role);
        Project updated = projectService.update(id, project);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(id, userId, role);
        projectService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<?> exportProject(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        Project project = projectService.findByIdForUser(id, userId, role);
        return ResponseEntity.ok(Map.of(
            "project", project,
            "message", "导出成功",
            "exportTime", java.time.LocalDateTime.now()
        ));
    }
}
