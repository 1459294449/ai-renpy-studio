package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {
    List<Character> findByProjectId(Long projectId);
    Character findByProjectIdAndCharacterKey(Long projectId, String characterKey);
}
