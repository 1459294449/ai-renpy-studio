package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.config.JwtUtil;
import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.service.ProjectService;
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
    public ResponseEntity<?> getProjects(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                        @RequestParam(required = false) String role) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("error", "未登录"));
            }
            String token = authHeader.substring(7);
            Long userId = JwtUtil.getUserId(token);
            String userRole = JwtUtil.getRole(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("error", "无效的Token"));
            }
            return ResponseEntity.ok(projectService.findAllForUser(userId, userRole));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "服务器错误: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProject(@PathVariable Long id) {
        Project project = projectService.findById(id);
        if (project == null) {
            return ResponseEntity.status(404).body(Map.of("error", "项目不存在"));
        }
        return ResponseEntity.ok(project);
    }

    @PostMapping
    public ResponseEntity<?> createProject(@RequestHeader(value = "Authorization") String authHeader,
                                          @RequestBody Project project) {
        Long userId = JwtUtil.getUserId(authHeader.substring(7));
        return ResponseEntity.ok(projectService.createForUser(userId, project));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody Project project) {
        Project updated = projectService.update(id, project);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<?> exportProject(@PathVariable Long id) {
        Project project = projectService.findById(id);
        if (project == null) {
            return ResponseEntity.status(404).body(Map.of("error", "项目不存在"));
        }
        return ResponseEntity.ok(Map.of(
            "project", project,
            "message", "导出成功",
            "exportTime", java.time.LocalDateTime.now()
        ));
    }
}
