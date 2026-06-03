package cn.edu.cuc.airenpy.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 节点实体类，包含其内容块（ContentBlock）的内嵌定义
 */
@Entity
@Table(name = "nodes")
public class Node {

    /**
     * 内容块（节点中的一段剧本指令）
     * type: scene / show / hide / music / say / narration
     */
    @Embeddable
    public static class ContentBlock {

        private String type;
        private String assetKey;
        private String characterKey;
        private String position;
        private String spriteSize;
        private String transition;
        private String text;
        private String musicAction;
        private String voiceAssetKey;
        private String voiceFilePath;

        public ContentBlock() {}

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getAssetKey() { return assetKey; }
        public void setAssetKey(String assetKey) { this.assetKey = assetKey; }
        public String getCharacterKey() { return characterKey; }
        public void setCharacterKey(String characterKey) { this.characterKey = characterKey; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public String getSpriteSize() { return spriteSize; }
        public void setSpriteSize(String spriteSize) { this.spriteSize = spriteSize; }
        public String getTransition() { return transition; }
        public void setTransition(String transition) { this.transition = transition; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getMusicAction() { return musicAction; }
        public void setMusicAction(String musicAction) { this.musicAction = musicAction; }
        public String getVoiceAssetKey() { return voiceAssetKey; }
        public void setVoiceAssetKey(String voiceAssetKey) { this.voiceAssetKey = voiceAssetKey; }
        public String getVoiceFilePath() { return voiceFilePath; }
        public void setVoiceFilePath(String voiceFilePath) { this.voiceFilePath = voiceFilePath; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long projectId;
    private String title;
    private String labelName;
    private String nodeType; // start, normal, ending
    @Column(length = 500)
    private String summary;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "node_blocks", joinColumns = @JoinColumn(name = "node_id"))
    @OrderColumn(name = "block_order")
    private List<ContentBlock> blocks = new ArrayList<>();
    private Double positionX;
    private Double positionY;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Node() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLabelName() { return labelName; }
    public void setLabelName(String labelName) { this.labelName = labelName; }
    public String getNodeType() { return nodeType; }
    public void setNodeType(String nodeType) { this.nodeType = nodeType; }
    public List<ContentBlock> getBlocks() { return blocks; }
    public void setBlocks(List<ContentBlock> blocks) { this.blocks = blocks; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Double getPositionX() { return positionX; }
    public void setPositionX(Double positionX) { this.positionX = positionX; }
    public Double getPositionY() { return positionY; }
    public void setPositionY(Double positionY) { this.positionY = positionY; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

}
