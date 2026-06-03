package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Node;

import java.util.List;

public interface NodeService {
    List<Node> findByProjectId(Long projectId);
    Node findById(Long id);
    Node create(Long projectId, Node node);
    Node update(Long id, Node node);
    void delete(Long id);
}
