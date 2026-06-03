package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.GuiConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GuiConfigRepository extends JpaRepository<GuiConfig, Long> {
    Optional<GuiConfig> findByProjectId(Long projectId);
}
