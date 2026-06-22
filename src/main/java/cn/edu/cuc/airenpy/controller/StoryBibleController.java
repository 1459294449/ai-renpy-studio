package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.StoryBible;
import cn.edu.cuc.airenpy.service.ProjectService;
import cn.edu.cuc.airenpy.service.StoryBibleService;
import jakarta.servlet.http.HttpServletRequest;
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

    @Autowired
    private ProjectService projectService;

    private void checkProjectOwnership(Long projectId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(projectId, userId, role);
    }

    @GetMapping("/story-bible/project/{projectId}")
    public ResponseEntity<?> getStoryBibles(@PathVariable Long projectId, HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        List<StoryBible> storyBibles = storyBibleService.findByProjectId(projectId);
        return ResponseEntity.ok(storyBibles);
    }

    @GetMapping("/story-bible/project/{projectId}/category/{category}")
    public ResponseEntity<?> getByCategory(@PathVariable Long projectId, @PathVariable String category,
                                          HttpServletRequest request) {
        checkProjectOwnership(projectId, request);
        List<StoryBible> all = storyBibleService.findByProjectId(projectId);
        List<StoryBible> filtered = all.stream()
            .filter(s -> category.equals(s.getCategory()))
            .toList();
        return ResponseEntity.ok(filtered);
    }

    @PostMapping("/story-bible")
    public ResponseEntity<?> createStoryBible(@RequestBody StoryBible storyBible, HttpServletRequest request) {
        checkProjectOwnership(storyBible.getProjectId(), request);
        StoryBible saved = storyBibleService.create(storyBible.getProjectId(), storyBible);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/story-bible/{id}")
    public ResponseEntity<?> updateStoryBible(@PathVariable Long id, @RequestBody StoryBible storyBible,
                                             HttpServletRequest request) {
        checkProjectOwnership(storyBible.getProjectId(), request);
        StoryBible updated = storyBibleService.update(id, storyBible);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/story-bible/{id}")
    public ResponseEntity<?> deleteStoryBible(@PathVariable Long id, HttpServletRequest request) {
        storyBibleService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
