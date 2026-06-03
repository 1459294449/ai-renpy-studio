package cn.edu.cuc.airenpy.service;

import java.util.Map;

public interface AiAssistantService {
    Map<String, Object> generateScript(Long projectId, String prompt);
    Map<String, Object> generateImage(String prompt, String style);
}
