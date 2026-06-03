package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.GuiConfig;
import cn.edu.cuc.airenpy.repository.GuiConfigRepository;
import cn.edu.cuc.airenpy.service.GuiConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GuiConfigServiceImpl implements GuiConfigService {

    @Autowired
    private GuiConfigRepository guiConfigRepository;

    @Override
    public GuiConfig findByProjectId(Long projectId) {
        GuiConfig config = guiConfigRepository.findByProjectId(projectId).orElse(null);
        if (config != null) {
            config.fillMissingDefaults();
        }
        return config;
    }

    @Override
    public GuiConfig createOrUpdate(Long projectId, GuiConfig guiConfig) {
        guiConfig.fillMissingDefaults();
        GuiConfig existing = findByProjectId(projectId);
        if (existing != null) {
            existing.setShowGameTitle(guiConfig.getShowGameTitle());
            existing.setGameVersion(guiConfig.getGameVersion());
            existing.setEnableSound(guiConfig.getEnableSound());
            existing.setEnableNotify(guiConfig.getEnableNotify());
            existing.setEnableVoice(guiConfig.getEnableVoice());
            existing.setThemeColor(guiConfig.getThemeColor());
            existing.setTextColor(guiConfig.getTextColor());
            existing.setDialogBgColor(guiConfig.getDialogBgColor());
            existing.setDialogBorderColor(guiConfig.getDialogBorderColor());
            existing.setNameplateColor(guiConfig.getNameplateColor());
            existing.setFontSize(guiConfig.getFontSize());
            existing.setFontFamily(guiConfig.getFontFamily());
            existing.setNameplateFontSize(guiConfig.getNameplateFontSize());
            existing.setMainMenuBg(guiConfig.getMainMenuBg());
            existing.setDialogBoxImage(guiConfig.getDialogBoxImage());
            existing.setNameplateImage(guiConfig.getNameplateImage());
            return guiConfigRepository.save(existing);
        } else {
            guiConfig.setProjectId(projectId);
            return guiConfigRepository.save(guiConfig);
        }
    }

    @Override
    public GuiConfig resetToDefault(Long projectId) {
        guiConfigRepository.findByProjectId(projectId).ifPresent(guiConfigRepository::delete);
        return GuiConfig.renpyDefault();
    }
}
