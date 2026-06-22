package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.service.CharacterService;
import cn.edu.cuc.airenpy.service.CharacterSpriteService;
import cn.edu.cuc.airenpy.service.VoiceSynthesisService;
import cn.edu.cuc.airenpy.support.ProjectAccessGuard;
import cn.edu.cuc.airenpy.support.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CharacterController {

    @Autowired
    private CharacterService characterService;

    @Autowired
    private CharacterSpriteService characterSpriteService;

    @Autowired
    private VoiceSynthesisService voiceSynthesisService;

    @Autowired
    private ProjectAccessGuard accessGuard;

    @GetMapping("/characters/project/{projectId}")
    public ResponseEntity<?> getCharacters(@PathVariable Long projectId, HttpServletRequest request) {
        accessGuard.checkAccess(projectId, request);
        List<Character> characters = characterService.findByProjectId(projectId);
        return ResponseEntity.ok(characters);
    }

    @PostMapping("/characters")
    public ResponseEntity<?> createCharacter(@RequestBody Character character, HttpServletRequest request) {
        accessGuard.checkOwnership(character.getProjectId(), request);
        Character saved = characterService.create(character.getProjectId(), character);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/characters/{id}")
    public ResponseEntity<?> updateCharacter(@PathVariable Long id, @RequestBody Character character,
                                            HttpServletRequest request) {
        Character existing = characterService.findById(id);
        if (existing != null) {
            accessGuard.checkOwnership(existing.getProjectId(), request);
        }
        Character updated = characterService.update(id, character);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/characters/{id}")
    public ResponseEntity<?> deleteCharacter(@PathVariable Long id, HttpServletRequest request) {
        Character existing = characterService.findById(id);
        if (existing != null) {
            accessGuard.checkOwnership(existing.getProjectId(), request);
        }
        characterService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PostMapping("/characters/{id}/generate-sprite")
    public ResponseEntity<?> generateSprite(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> request) {
        try {
            return ResponseEntity.ok(characterSpriteService.generateSprite(id, request));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(500).body(Map.of("error", "立绘生成被中断"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(400).body(Map.of("error", "立绘生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/characters/{id}/generate-voice")
    public ResponseEntity<?> generateVoice(@PathVariable Long id) {
        try {
            Character character = voiceSynthesisService.generateCharacterVoice(id);
            return ResponseEntity.ok(character);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/characters/{id}/generate-expression-sheet")
    public ResponseEntity<?> generateExpressionSheet(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> request) {
        try {
            return ResponseEntity.ok(characterSpriteService.generateExpressionSheet(id, request));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return ResponseEntity.status(400).body(Map.of("error", "表情合集生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/characters/{id}/split-expression-sheet")
    public ResponseEntity<?> splitExpressionSheet(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> request) {
        try {
            return ResponseEntity.ok(characterSpriteService.splitExpressionSheet(id, request));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(400).body(Map.of("error", "表情合集切分失败: " + e.getMessage()));
        }
    }
}
