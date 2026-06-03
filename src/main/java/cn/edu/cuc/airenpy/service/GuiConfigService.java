package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.GuiConfig;

public interface GuiConfigService {
    GuiConfig findByProjectId(Long projectId);
    GuiConfig createOrUpdate(Long projectId, GuiConfig guiConfig);
    GuiConfig resetToDefault(Long projectId);
}
