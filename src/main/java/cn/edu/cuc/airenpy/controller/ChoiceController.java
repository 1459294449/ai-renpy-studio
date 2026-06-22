package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Choice;
import cn.edu.cuc.airenpy.service.ChoiceService;
import cn.edu.cuc.airenpy.support.ProjectAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChoiceController {

    @Autowired
    private ChoiceService choiceService;

    @Autowired
    private ProjectAccessGuard accessGuard;

    @GetMapping("/choices/project/{projectId}")
    public ResponseEntity<?> getChoices(@PathVariable Long projectId, HttpServletRequest request) {
        accessGuard.checkAccess(projectId, request);
        List<Choice> choices = choiceService.findByProjectId(projectId);
        return ResponseEntity.ok(choices);
    }

    @GetMapping("/choices/node/{sourceNodeId}")
    public ResponseEntity<?> getChoicesByNode(@PathVariable Long sourceNodeId) {
        List<Choice> choices = choiceService.findBySourceNodeId(sourceNodeId);
        return ResponseEntity.ok(choices);
    }

    @PostMapping("/choices")
    public ResponseEntity<?> createChoice(@RequestBody Choice choice, HttpServletRequest request) {
        accessGuard.checkOwnership(choice.getProjectId(), request);
        Choice saved = choiceService.create(choice.getProjectId(), choice);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/choices/{id}")
    public ResponseEntity<?> updateChoice(@PathVariable Long id, @RequestBody Choice choice, HttpServletRequest request) {
        Choice existing = choiceService.findById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "选项不存在"));
        }
        accessGuard.checkOwnership(existing.getProjectId(), request);
        Choice updated = choiceService.update(id, choice);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/choices/{id}")
    public ResponseEntity<?> deleteChoice(@PathVariable Long id, HttpServletRequest request) {
        Choice existing = choiceService.findById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("error", "选项不存在"));
        }
        accessGuard.checkOwnership(existing.getProjectId(), request);
        choiceService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
