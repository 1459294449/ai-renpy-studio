package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.service.ProjectService;
import cn.edu.cuc.airenpy.service.RenpyWebBuildService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class WebBuildController {

    @Autowired
    private RenpyWebBuildService renpyWebBuildService;

    @Autowired
    private ProjectService projectService;

    private void checkProjectOwnership(Long projectId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(projectId, userId, role);
    }

    @GetMapping("/web-build")
    public ResponseEntity<?> getWebBuildStatus(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        return ResponseEntity.ok(renpyWebBuildService.getBuildStatusInfo(projectId));
    }

    @GetMapping("/web-build/status")
    public ResponseEntity<?> getWebBuildStatusDetail(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        return ResponseEntity.ok(renpyWebBuildService.getBuildStatusInfo(projectId));
    }

    @PostMapping("/web-build")
    public ResponseEntity<?> startWebBuild(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        return ResponseEntity.ok(renpyWebBuildService.buildWebVersion(projectId));
    }
}
