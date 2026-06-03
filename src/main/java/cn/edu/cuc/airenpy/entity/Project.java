package cn.edu.cuc.airenpy.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 项目实体类
 */
@Entity
@Table(name = "projects")
public class Project {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(length = 2000)
    private String description;
    @Column(length = 4000)
    private String settingText;
    private Long ownerId;
    private String status; // active, archived, deleted
    @Column(length = 1000)
    private String coverImage;
    @Column(length = 1000)
    private String artStyle;
    @Column(length = 1000)
    private String narrativeStyle;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Project() {
        this.status = "active";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSettingText() { return settingText; }
    public void setSettingText(String settingText) { this.settingText = settingText; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public String getArtStyle() { return artStyle; }
    public void setArtStyle(String artStyle) { this.artStyle = artStyle; }
    public String getNarrativeStyle() { return narrativeStyle; }
    public void setNarrativeStyle(String narrativeStyle) { this.narrativeStyle = narrativeStyle; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

}
