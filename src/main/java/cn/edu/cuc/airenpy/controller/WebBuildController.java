package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.service.RenpyWebBuildService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class WebBuildController {

    @Autowired
    private RenpyWebBuildService renpyWebBuildService;

    @GetMapping("/web-build")
    public ResponseEntity<?> getWebBuildStatus(@PathVariable Long projectId) {
        return ResponseEntity.ok(renpyWebBuildService.getBuildStatusInfo(projectId));
    }

    @GetMapping("/web-build/status")
    public ResponseEntity<?> getWebBuildStatusDetail(@PathVariable Long projectId) {
        return ResponseEntity.ok(renpyWebBuildService.getBuildStatusInfo(projectId));
    }

    @PostMapping("/web-build")
    public ResponseEntity<?> startWebBuild(@PathVariable Long projectId) {
        return ResponseEntity.ok(renpyWebBuildService.buildWebVersion(projectId));
    }
}
