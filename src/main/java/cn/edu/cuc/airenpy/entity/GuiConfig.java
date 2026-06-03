package cn.edu.cuc.airenpy.entity;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * GUI 配置实体类，每个项目对应一条记录
 */
@Entity
@Table(name = "gui_configs")
public class GuiConfig {

    public static final Boolean DEFAULT_SHOW_GAME_TITLE = true;
    public static final String DEFAULT_GAME_VERSION = "1.0";
    public static final Boolean DEFAULT_ENABLE_SOUND = true;
    public static final Boolean DEFAULT_ENABLE_NOTIFY = true;
    public static final Boolean DEFAULT_ENABLE_VOICE = true;
    public static final String DEFAULT_THEME_COLOR = "#00b8c3";
    public static final String DEFAULT_TEXT_COLOR = "#ffffff";
    public static final String DEFAULT_DIALOG_BG_COLOR = "rgba(0,0,0,0.65)";
    public static final String DEFAULT_DIALOG_BORDER_COLOR = "#000000";
    public static final String DEFAULT_NAMEPLATE_COLOR = "#00b8c3";
    public static final Integer DEFAULT_FONT_SIZE = 22;
    public static final String DEFAULT_FONT_FAMILY = "DejaVuSans";
    public static final Integer DEFAULT_NAMEPLATE_FONT_SIZE = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long projectId;

    // ===== 通用设置 =====
    private Boolean showGameTitle;
    private String gameVersion;
    private Boolean enableSound;
    private Boolean enableNotify;
    private Boolean enableVoice;

    // ===== 颜色主题 =====
    private String themeColor;
    private String textColor;
    private String dialogBgColor;
    private String dialogBorderColor;
    private String nameplateColor;

    // ===== 字体设置 =====
    private Integer fontSize;
    private String fontFamily;
    private Integer nameplateFontSize;

    // ===== 界面图片 =====
    private String mainMenuBg;
    private String dialogBoxImage;
    private String nameplateImage;

    public GuiConfig() {
        applyRenpyDefaults();
    }

    public static GuiConfig renpyDefault() {
        return new GuiConfig();
    }

    public void applyRenpyDefaults() {
        this.showGameTitle = DEFAULT_SHOW_GAME_TITLE;
        this.gameVersion = DEFAULT_GAME_VERSION;
        this.enableSound = DEFAULT_ENABLE_SOUND;
        this.enableNotify = DEFAULT_ENABLE_NOTIFY;
        this.enableVoice = DEFAULT_ENABLE_VOICE;
        this.themeColor = DEFAULT_THEME_COLOR;
        this.textColor = DEFAULT_TEXT_COLOR;
        this.dialogBgColor = DEFAULT_DIALOG_BG_COLOR;
        this.dialogBorderColor = DEFAULT_DIALOG_BORDER_COLOR;
        this.nameplateColor = DEFAULT_NAMEPLATE_COLOR;
        this.fontSize = DEFAULT_FONT_SIZE;
        this.fontFamily = DEFAULT_FONT_FAMILY;
        this.nameplateFontSize = DEFAULT_NAMEPLATE_FONT_SIZE;
        this.mainMenuBg = null;
        this.dialogBoxImage = null;
        this.nameplateImage = null;
    }

    public void fillMissingDefaults() {
        if (showGameTitle == null) showGameTitle = DEFAULT_SHOW_GAME_TITLE;
        if (isBlank(gameVersion)) gameVersion = DEFAULT_GAME_VERSION;
        if (enableSound == null) enableSound = DEFAULT_ENABLE_SOUND;
        if (enableNotify == null) enableNotify = DEFAULT_ENABLE_NOTIFY;
        if (enableVoice == null) enableVoice = DEFAULT_ENABLE_VOICE;
        if (isBlank(themeColor)) themeColor = DEFAULT_THEME_COLOR;
        if (isBlank(textColor)) textColor = DEFAULT_TEXT_COLOR;
        if (isBlank(dialogBgColor)) dialogBgColor = DEFAULT_DIALOG_BG_COLOR;
        if (isBlank(dialogBorderColor)) dialogBorderColor = DEFAULT_DIALOG_BORDER_COLOR;
        if (isBlank(nameplateColor)) nameplateColor = DEFAULT_NAMEPLATE_COLOR;
        if (fontSize == null) fontSize = DEFAULT_FONT_SIZE;
        if (isBlank(fontFamily)) fontFamily = DEFAULT_FONT_FAMILY;
        if (nameplateFontSize == null) nameplateFontSize = DEFAULT_NAMEPLATE_FONT_SIZE;
    }

    public boolean hasCustomVisualSettings() {
        fillMissingDefaults();
        return !sameColor(themeColor, DEFAULT_THEME_COLOR)
                || !sameColor(textColor, DEFAULT_TEXT_COLOR)
                || !Objects.equals(dialogBgColor, DEFAULT_DIALOG_BG_COLOR)
                || !sameColor(dialogBorderColor, DEFAULT_DIALOG_BORDER_COLOR)
                || !sameColor(nameplateColor, DEFAULT_NAMEPLATE_COLOR)
                || !Objects.equals(fontSize, DEFAULT_FONT_SIZE)
                || !Objects.equals(fontFamily, DEFAULT_FONT_FAMILY)
                || !Objects.equals(nameplateFontSize, DEFAULT_NAMEPLATE_FONT_SIZE)
                || !isBlank(mainMenuBg)
                || !isBlank(dialogBoxImage)
                || !isBlank(nameplateImage);
    }

    private static boolean sameColor(String a, String b) {
        if (a == null || b == null) {
            return Objects.equals(a, b);
        }
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Boolean getShowGameTitle() { return showGameTitle; }
    public void setShowGameTitle(Boolean showGameTitle) { this.showGameTitle = showGameTitle; }
    public String getGameVersion() { return gameVersion; }
    public void setGameVersion(String gameVersion) { this.gameVersion = gameVersion; }
    public Boolean getEnableSound() { return enableSound; }
    public void setEnableSound(Boolean enableSound) { this.enableSound = enableSound; }
    public Boolean getEnableNotify() { return enableNotify; }
    public void setEnableNotify(Boolean enableNotify) { this.enableNotify = enableNotify; }
    public Boolean getEnableVoice() { return enableVoice; }
    public void setEnableVoice(Boolean enableVoice) { this.enableVoice = enableVoice; }

    public String getThemeColor() { return themeColor; }
    public void setThemeColor(String themeColor) { this.themeColor = themeColor; }
    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) { this.textColor = textColor; }
    public String getDialogBgColor() { return dialogBgColor; }
    public void setDialogBgColor(String dialogBgColor) { this.dialogBgColor = dialogBgColor; }
    public String getDialogBorderColor() { return dialogBorderColor; }
    public void setDialogBorderColor(String dialogBorderColor) { this.dialogBorderColor = dialogBorderColor; }
    public String getNameplateColor() { return nameplateColor; }
    public void setNameplateColor(String nameplateColor) { this.nameplateColor = nameplateColor; }

    public Integer getFontSize() { return fontSize; }
    public void setFontSize(Integer fontSize) { this.fontSize = fontSize; }
    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }
    public Integer getNameplateFontSize() { return nameplateFontSize; }
    public void setNameplateFontSize(Integer nameplateFontSize) { this.nameplateFontSize = nameplateFontSize; }

    public String getMainMenuBg() { return mainMenuBg; }
    public void setMainMenuBg(String mainMenuBg) { this.mainMenuBg = mainMenuBg; }
    public String getDialogBoxImage() { return dialogBoxImage; }
    public void setDialogBoxImage(String dialogBoxImage) { this.dialogBoxImage = dialogBoxImage; }
    public String getNameplateImage() { return nameplateImage; }
    public void setNameplateImage(String nameplateImage) { this.nameplateImage = nameplateImage; }
}
