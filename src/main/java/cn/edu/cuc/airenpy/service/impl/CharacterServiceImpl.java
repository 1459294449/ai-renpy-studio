package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.repository.CharacterRepository;
import cn.edu.cuc.airenpy.service.CharacterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CharacterServiceImpl implements CharacterService {

    @Autowired
    private CharacterRepository characterRepository;

    @Override
    public List<Character> findByProjectId(Long projectId) {
        return characterRepository.findByProjectId(projectId);
    }

    @Override
    public Character findById(Long id) {
        return characterRepository.findById(id).orElse(null);
    }

    @Override
    public Character create(Long projectId, Character character) {
        character.setProjectId(projectId);
        return characterRepository.save(character);
    }

    @Override
    public Character update(Long id, Character character) {
        Character existing = findById(id);
        if (existing == null) {
            throw new RuntimeException("角色不存在");
        }
        existing.setDisplayName(character.getDisplayName());
        existing.setGender(character.getGender());
        existing.setDescription(character.getDescription());
        existing.setPersonality(character.getPersonality());
        existing.setAppearance(character.getAppearance());
        existing.setVoicePrompt(character.getVoicePrompt());
        existing.setVoiceId(character.getVoiceId());
        existing.setVoiceSamplePath(character.getVoiceSamplePath());
        return characterRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        characterRepository.deleteById(id);
    }
}
