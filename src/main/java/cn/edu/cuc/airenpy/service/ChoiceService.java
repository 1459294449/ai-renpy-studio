package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Choice;

import java.util.List;

public interface ChoiceService {
    List<Choice> findByProjectId(Long projectId);
    List<Choice> findBySourceNodeId(Long sourceNodeId);
    Choice findById(Long id);
    Choice create(Long projectId, Choice choice);
    Choice update(Long id, Choice choice);
    void delete(Long id);
}
