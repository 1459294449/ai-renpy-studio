package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.StoryBible;
import cn.edu.cuc.airenpy.service.StoryBibleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StoryBibleController {

    @Autowired
    private StoryBibleService storyBibleService;

    @GetMapping("/story-bible/project/{projectId}")
    public ResponseEntity<?> getStoryBibles(@PathVariable Long projectId) {
        List<StoryBible> storyBibles = storyBibleService.findByProjectId(projectId);
        return ResponseEntity.ok(storyBibles);
    }

    @GetMapping("/story-bible/project/{projectId}/category/{category}")
    public ResponseEntity<?> getByCategory(@PathVariable Long projectId, @PathVariable String category) {
        List<StoryBible> all = storyBibleService.findByProjectId(projectId);
        List<StoryBible> filtered = all.stream()
            .filter(s -> category.equals(s.getCategory()))
            .toList();
        return ResponseEntity.ok(filtered);
    }

    @PostMapping("/story-bible")
    public ResponseEntity<?> createStoryBible(@RequestBody StoryBible storyBible) {
        StoryBible saved = storyBibleService.create(storyBible.getProjectId(), storyBible);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/story-bible/{id}")
    public ResponseEntity<?> updateStoryBible(@PathVariable Long id, @RequestBody StoryBible storyBible) {
        StoryBible updated = storyBibleService.update(id, storyBible);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/story-bible/{id}")
    public ResponseEntity<?> deleteStoryBible(@PathVariable Long id) {
        storyBibleService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
