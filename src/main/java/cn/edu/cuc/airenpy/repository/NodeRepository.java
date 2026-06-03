package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NodeRepository extends JpaRepository<Node, Long> {
    List<Node> findByProjectId(Long projectId);
}
