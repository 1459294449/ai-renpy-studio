package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Choice;
import cn.edu.cuc.airenpy.service.ChoiceService;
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

    @GetMapping("/choices/project/{projectId}")
    public ResponseEntity<?> getChoices(@PathVariable Long projectId) {
        List<Choice> choices = choiceService.findByProjectId(projectId);
        return ResponseEntity.ok(choices);
    }

    @GetMapping("/choices/node/{sourceNodeId}")
    public ResponseEntity<?> getChoicesByNode(@PathVariable Long sourceNodeId) {
        List<Choice> choices = choiceService.findBySourceNodeId(sourceNodeId);
        return ResponseEntity.ok(choices);
    }

    @PostMapping("/choices")
    public ResponseEntity<?> createChoice(@RequestBody Choice choice) {
        Choice saved = choiceService.create(choice.getProjectId(), choice);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/choices/{id}")
    public ResponseEntity<?> updateChoice(@PathVariable Long id, @RequestBody Choice choice) {
        choice.setId(id);
        Choice saved = choiceService.create(choice.getProjectId(), choice);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/choices/{id}")
    public ResponseEntity<?> deleteChoice(@PathVariable Long id) {
        choiceService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
