package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.service.AssetGenerationService;
import cn.edu.cuc.airenpy.service.AssetService;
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
public class AssetController {

    @Autowired
    private AssetService assetService;

    @Autowired
    private AssetGenerationService assetGenerationService;

    @Autowired
    private ProjectAccessGuard accessGuard;

    @GetMapping("/assets/project/{projectId}")
    public ResponseEntity<?> getAssets(@PathVariable Long projectId, HttpServletRequest request) {
        accessGuard.checkAccess(projectId, request);
        List<Asset> assets = assetService.findByProjectId(projectId);
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/assets/gallery")
    public ResponseEntity<?> getGallery(@RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(assetGenerationService.getGallery(limit));
    }

    @PostMapping("/assets")
    public ResponseEntity<?> createAsset(@RequestBody Asset asset) {
        Asset saved = assetService.create(asset.getProjectId(), asset);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/assets/{id}")
    public ResponseEntity<?> updateAsset(@PathVariable Long id, @RequestBody Asset asset) {
        asset.setId(id);
        Asset saved = assetService.create(asset.getProjectId(), asset);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/assets/{id}")
    public ResponseEntity<?> deleteAsset(@PathVariable Long id) {
        assetService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PostMapping("/assets/{id}/remove-background")
    public ResponseEntity<?> removeAssetBackground(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(assetGenerationService.removeBackground(id));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(400).body(Map.of("error", "抠图失败: " + e.getMessage()));
        }
    }

    @PostMapping("/assets/ai-generate")
    public ResponseEntity<?> aiGenerateBackground(@RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(assetGenerationService.generateBackground(request));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/assets/ai-generate-music")
    public ResponseEntity<?> aiGenerateMusic(@RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(assetGenerationService.generateMusic(request));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}
