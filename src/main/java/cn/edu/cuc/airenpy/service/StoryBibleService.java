package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.StoryBible;

import java.util.List;

public interface StoryBibleService {
    List<StoryBible> findByProjectId(Long projectId);
    StoryBible findById(Long id);
    StoryBible create(Long projectId, StoryBible storyBible);
    StoryBible update(Long id, StoryBible storyBible);
    void delete(Long id);
}
