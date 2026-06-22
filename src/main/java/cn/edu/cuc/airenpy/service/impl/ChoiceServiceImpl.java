package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Choice;
import cn.edu.cuc.airenpy.repository.ChoiceRepository;
import cn.edu.cuc.airenpy.service.ChoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChoiceServiceImpl implements ChoiceService {

    @Autowired
    private ChoiceRepository choiceRepository;

    @Override
    public List<Choice> findByProjectId(Long projectId) {
        return choiceRepository.findByProjectId(projectId);
    }

    @Override
    public List<Choice> findBySourceNodeId(Long sourceNodeId) {
        return choiceRepository.findBySourceNodeId(sourceNodeId);
    }

    @Override
    public Choice findById(Long id) {
        return choiceRepository.findById(id).orElse(null);
    }

    @Override
    public Choice create(Long projectId, Choice choice) {
        choice.setProjectId(projectId);
        return choiceRepository.save(choice);
    }

    @Override
    public Choice update(Long id, Choice choice) {
        Choice existing = choiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("选项不存在"));
        if (choice.getChoiceText() != null) {
            existing.setChoiceText(choice.getChoiceText());
        }
        if (choice.getTargetNodeId() != null) {
            existing.setTargetNodeId(choice.getTargetNodeId());
        }
        if (choice.getSourceNodeId() != null) {
            existing.setSourceNodeId(choice.getSourceNodeId());
        }
        if (choice.getSortOrder() != null) {
            existing.setSortOrder(choice.getSortOrder());
        }
        return choiceRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        choiceRepository.deleteById(id);
    }
}
