package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.StoryBible;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryBibleRepository extends JpaRepository<StoryBible, Long> {
    List<StoryBible> findByProjectId(Long projectId);
}
