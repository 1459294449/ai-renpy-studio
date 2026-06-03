package cn.edu.cuc.airenpy.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 角色实体类（视觉小说中的角色）
 */
@Entity
@Table(name = "characters")
public class Character {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long projectId;
    private String characterKey;
    private String displayName;
    private String gender;
    private String description;
    private String personality;
    private String appearance;
    @Column(length = 1000)
    private String voicePrompt;
    private String voiceId;
    private String voiceSamplePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Character() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getCharacterKey() { return characterKey; }
    public void setCharacterKey(String characterKey) { this.characterKey = characterKey; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPersonality() { return personality; }
    public void setPersonality(String personality) { this.personality = personality; }
    public String getAppearance() { return appearance; }
    public void setAppearance(String appearance) { this.appearance = appearance; }
    public String getVoicePrompt() { return voicePrompt; }
    public void setVoicePrompt(String voicePrompt) { this.voicePrompt = voicePrompt; }
    public String getVoiceId() { return voiceId; }
    public void setVoiceId(String voiceId) { this.voiceId = voiceId; }
    public String getVoiceSamplePath() { return voiceSamplePath; }
    public void setVoiceSamplePath(String voiceSamplePath) { this.voiceSamplePath = voiceSamplePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

}
