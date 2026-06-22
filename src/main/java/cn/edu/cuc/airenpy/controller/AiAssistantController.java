package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.service.ScriptGenerationService;
import cn.edu.cuc.airenpy.support.ProjectAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AiAssistantController {

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    @Autowired
    private ProjectAccessGuard accessGuard;

    @PostMapping("/projects/{projectId}/generate-script")
    public ResponseEntity<?> generateScript(@PathVariable Long projectId, @RequestBody(required = false) Map<String, String> request,
                                            HttpServletRequest httpRequest) {
        accessGuard.checkOwnership(projectId, httpRequest);
        return ResponseEntity.ok(Map.of("script", scriptGenerationService.buildScript(projectId)));
    }

    @PostMapping("/ai-assistant/summary")
    public ResponseEntity<?> generateSummary(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("summary", "这是一个AI生成的剧情摘要"));
    }

    @PostMapping("/ai-assistant/dialogue")
    public ResponseEntity<?> generateDialogue(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("text", "这是一段AI生成的对话"));
    }

    @PostMapping("/ai-assistant/narration")
    public ResponseEntity<?> generateNarration(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("text", "这是一段AI生成的旁白"));
    }

    @PostMapping("/ai-assistant/image-prompt")
    public ResponseEntity<?> generateImagePrompt(@RequestBody Map<String, Object> request) {
        String description = String.valueOf(request.getOrDefault("description", ""));
        String prompt = String.join(", ",
            "visual novel background",
            "Ren'Py background asset",
            "16:9 wide composition",
            "1920x1080 resolution",
            "landscape orientation",
            "no characters",
            "no text",
            "no watermark",
            "high quality anime background",
            description == null || description.isBlank() ? "scene description not specified" : description
        );
        return ResponseEntity.ok(Map.of("prompt", prompt));
    }
}
