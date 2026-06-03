package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.Choice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChoiceRepository extends JpaRepository<Choice, Long> {
    List<Choice> findByProjectId(Long projectId);
    List<Choice> findBySourceNodeId(Long sourceNodeId);
}
