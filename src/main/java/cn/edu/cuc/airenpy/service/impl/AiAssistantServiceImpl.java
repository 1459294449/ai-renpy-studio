package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    @Value("${dashscope.api-key:}")
    private String dashscopeApiKey;

    @Override
    public Map<String, Object> generateScript(Long projectId, String prompt) {
        // 这里可以接入实际的AI服务
        Map<String, Object> result = new HashMap<>();
        result.put("content", "生成的脚本内容示例...");
        result.put("suggestion", "这是一个AI生成的建议");
        return result;
    }

    @Override
    public Map<String, Object> generateImage(String prompt, String style) {
        // 这里可以接入实际的图像生成服务
        Map<String, Object> result = new HashMap<>();
        result.put("imageUrl", "/uploads/generated/sample.png");
        result.put("prompt", prompt);
        result.put("style", style);
        return result;
    }
}
