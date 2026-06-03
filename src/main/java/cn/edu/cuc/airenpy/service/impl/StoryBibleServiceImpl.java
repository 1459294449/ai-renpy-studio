package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.StoryBible;
import cn.edu.cuc.airenpy.repository.StoryBibleRepository;
import cn.edu.cuc.airenpy.service.StoryBibleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StoryBibleServiceImpl implements StoryBibleService {

    @Autowired
    private StoryBibleRepository storyBibleRepository;

    @Override
    public List<StoryBible> findByProjectId(Long projectId) {
        return storyBibleRepository.findByProjectId(projectId);
    }

    @Override
    public StoryBible findById(Long id) {
        return storyBibleRepository.findById(id).orElse(null);
    }

    @Override
    public StoryBible create(Long projectId, StoryBible storyBible) {
        storyBible.setProjectId(projectId);
        storyBible.setCreatedAt(LocalDateTime.now());
        storyBible.setUpdatedAt(LocalDateTime.now());
        return storyBibleRepository.save(storyBible);
    }

    @Override
    public StoryBible update(Long id, StoryBible storyBible) {
        StoryBible existing = findById(id);
        if (existing == null) {
            throw new RuntimeException("故事设定条目不存在");
        }
        existing.setCategory(storyBible.getCategory());
        existing.setEntryKey(storyBible.getEntryKey());
        existing.setContent(storyBible.getContent());
        existing.setTriggerKeywords(storyBible.getTriggerKeywords());
        existing.setUpdatedAt(LocalDateTime.now());
        return storyBibleRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        storyBibleRepository.deleteById(id);
    }
}
