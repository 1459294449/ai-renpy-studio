package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.GuiConfig;
import cn.edu.cuc.airenpy.service.GuiConfigService;
import cn.edu.cuc.airenpy.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/gui-config")
public class GuiConfigController {

    @Autowired
    private GuiConfigService guiConfigService;

    @Autowired
    private ProjectService projectService;

    private void checkProjectOwnership(Long projectId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(projectId, userId, role);
    }

    @GetMapping
    public ResponseEntity<?> getGuiConfig(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        GuiConfig config = guiConfigService.findByProjectId(projectId);
        if (config == null) {
            return ResponseEntity.ok(GuiConfig.renpyDefault()); // 返回 Ren'Py 默认配置
        }
        return ResponseEntity.ok(config);
    }

    @PostMapping
    public ResponseEntity<?> saveGuiConfig(@PathVariable Long projectId, @RequestBody GuiConfig guiConfig,
                                          HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        GuiConfig saved = guiConfigService.createOrUpdate(projectId, guiConfig);
        return ResponseEntity.ok(saved);
    }

    @PutMapping
    public ResponseEntity<?> updateGuiConfig(@PathVariable Long projectId, @RequestBody GuiConfig guiConfig,
                                            HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        GuiConfig saved = guiConfigService.createOrUpdate(projectId, guiConfig);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping
    public ResponseEntity<?> resetGuiConfig(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        return ResponseEntity.ok(guiConfigService.resetToDefault(projectId));
    }
}
