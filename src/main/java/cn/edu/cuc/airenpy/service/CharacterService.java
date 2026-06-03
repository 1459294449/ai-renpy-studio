package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Character;

import java.util.List;

public interface CharacterService {
    List<Character> findByProjectId(Long projectId);
    Character findById(Long id);
    Character create(Long projectId, Character character);
    Character update(Long id, Character character);
    void delete(Long id);
}
