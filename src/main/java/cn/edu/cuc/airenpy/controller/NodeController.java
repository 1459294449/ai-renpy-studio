package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Node;
import cn.edu.cuc.airenpy.service.NodeService;
import cn.edu.cuc.airenpy.service.VoiceSynthesisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class NodeController {

    @Autowired
    private NodeService nodeService;

    @Autowired
    private VoiceSynthesisService voiceSynthesisService;

    @GetMapping("/nodes/project/{projectId}")
    public ResponseEntity<?> getNodes(@PathVariable Long projectId) {
        List<Node> nodes = nodeService.findByProjectId(projectId);
        return ResponseEntity.ok(nodes);
    }

    @GetMapping("/nodes/{id}")
    public ResponseEntity<?> getNode(@PathVariable Long id) {
        Node node = nodeService.findById(id);
        if (node == null) {
            return ResponseEntity.status(404).body(Map.of("error", "节点不存在"));
        }
        return ResponseEntity.ok(node);
    }

    @PostMapping("/nodes")
    public ResponseEntity<?> createNode(@RequestBody Node node) {
        Node saved = nodeService.create(node.getProjectId(), node);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/nodes/{id}")
    public ResponseEntity<?> updateNode(@PathVariable Long id, @RequestBody Node node) {
        Node updated = nodeService.update(id, node);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/nodes/{id}")
    public ResponseEntity<?> deleteNode(@PathVariable Long id) {
        nodeService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PostMapping("/nodes/{id}/ai/continue")
    public ResponseEntity<?> aiContinue(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("content", "AI生成的续写内容..."));
    }

    @PostMapping("/nodes/{id}/blocks/{blockIndex}/generate-voice")
    public ResponseEntity<?> generateBlockVoice(@PathVariable Long id, @PathVariable int blockIndex) {
        try {
            Node updated = voiceSynthesisService.generateBlockVoice(id, blockIndex);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}
