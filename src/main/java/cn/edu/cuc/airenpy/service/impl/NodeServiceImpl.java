package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Node;
import cn.edu.cuc.airenpy.repository.NodeRepository;
import cn.edu.cuc.airenpy.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NodeServiceImpl implements NodeService {

    @Autowired
    private NodeRepository nodeRepository;

    @Override
    public List<Node> findByProjectId(Long projectId) {
        return nodeRepository.findByProjectId(projectId);
    }

    @Override
    public Node findById(Long id) {
        return nodeRepository.findById(id).orElse(null);
    }

    @Override
    public Node create(Long projectId, Node node) {
        node.setProjectId(projectId);
        return nodeRepository.save(node);
    }

    @Override
    public Node update(Long id, Node node) {
        Node existing = findById(id);
        if (existing == null) {
            throw new RuntimeException("节点不存在");
        }
        existing.setTitle(node.getTitle());
        existing.setLabelName(node.getLabelName());
        existing.setNodeType(node.getNodeType());
        existing.setSummary(node.getSummary());
        existing.setBlocks(node.getBlocks());
        existing.setPositionX(node.getPositionX());
        existing.setPositionY(node.getPositionY());
        return nodeRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        nodeRepository.deleteById(id);
    }
}
