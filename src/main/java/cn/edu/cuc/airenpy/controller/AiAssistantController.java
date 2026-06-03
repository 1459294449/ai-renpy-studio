package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Choice;
import cn.edu.cuc.airenpy.entity.Node;
import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.repository.CharacterRepository;
import cn.edu.cuc.airenpy.repository.ChoiceRepository;
import cn.edu.cuc.airenpy.repository.NodeRepository;
import cn.edu.cuc.airenpy.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AiAssistantController {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private ChoiceRepository choiceRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private CharacterRepository characterRepository;

    @PostMapping("/projects/{projectId}/generate-script")
    public ResponseEntity<?> generateScript(@PathVariable Long projectId, @RequestBody(required = false) Map<String, String> request) {
        return ResponseEntity.ok(Map.of("script", buildScript(projectId)));
    }

    @PostMapping("/projects/{projectId}/generate-image")
    public ResponseEntity<?> generateImage(@PathVariable Long projectId, @RequestBody(required = false) Map<String, String> request) {
        String prompt = request != null ? request.getOrDefault("prompt", "") : "";
        String style = request != null ? request.getOrDefault("style", "default") : "default";
        return ResponseEntity.ok(aiAssistantService.generateImage(prompt, style));
    }

    @PostMapping("/ai-assistant/summary")
    public ResponseEntity<?> generateSummary(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("summary", "这是一个AI生成的剧情摘要"));
    }

    @PostMapping("/ai-assistant/dialogue")
    public ResponseEntity<?> generateDialogue(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("text", "这是一段AI生成的对话"));
    }

    @PostMapping("/ai-assistant/narration")
    public ResponseEntity<?> generateNarration(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(Map.of("text", "这是一段AI生成的旁白"));
    }

    @PostMapping("/ai-assistant/image-prompt")
    public ResponseEntity<?> generateImagePrompt(@RequestBody Map<String, Object> request) {
        String description = String.valueOf(request.getOrDefault("description", ""));
        String prompt = String.join(", ",
            "visual novel background",
            "Ren'Py background asset",
            "16:9 wide composition",
            "1920x1080 resolution",
            "landscape orientation",
            "no characters",
            "no text",
            "no watermark",
            "high quality anime background",
            description == null || description.isBlank() ? "scene description not specified" : description
        );
        return ResponseEntity.ok(Map.of("prompt", prompt));
    }

    private String buildScript(Long projectId) {
        List<Node> nodes = nodeRepository.findByProjectId(projectId);
        Map<Long, Node> nodeMap = nodes.stream()
            .filter(node -> node.getId() != null)
            .collect(Collectors.toMap(Node::getId, node -> node));
        Map<Long, String> labelMap = createRenpyLabelMap(nodes);
        StringBuilder script = new StringBuilder("# Generated Ren'Py Script\n\n");
        appendMusicHelpers(script);
        appendCharacterDefinitions(script, projectId);

        for (Node node : nodes) {
            script.append("label ").append(labelMap.get(node.getId())).append(":\n");

            if (node.getBlocks() != null) {
                for (Node.ContentBlock block : node.getBlocks()) {
                    appendBlock(projectId, script, block);
                }
            }

            List<Choice> choices = choiceRepository.findBySourceNodeId(node.getId()).stream()
                .sorted(Comparator.comparing(choice -> choice.getSortOrder() == null ? 0 : choice.getSortOrder()))
                .toList();
            if (!choices.isEmpty()) {
                if (isSequentialChoice(choices)) {
                    appendJump(script, nodeMap.get(choices.get(0).getTargetNodeId()), labelMap, 4);
                } else {
                    script.append("    menu:\n");
                    for (Choice choice : choices) {
                        Node target = nodeMap.get(choice.getTargetNodeId());
                        script.append("        \"").append(escape(choiceMenuText(choice, target), "继续")).append("\":\n");
                        appendJump(script, target, labelMap, 12);
                    }
                }
            } else if ("ending".equals(node.getNodeType())) {
                script.append("    return\n");
            } else if (node.getBlocks() == null || node.getBlocks().isEmpty()) {
                script.append("    pass\n");
            }
            script.append("\n");
        }

        return script.toString();
    }

    private Map<Long, String> createRenpyLabelMap(List<Node> nodes) {
        Map<Long, String> labelMap = new LinkedHashMap<>();
        Set<String> usedLabels = new HashSet<>();

        for (Node node : nodes) {
            if (node.getId() == null) {
                continue;
            }

            String fallback = "node_" + node.getId();
            String baseLabel = safeIdentifier(node.getLabelName(), fallback);
            String label = baseLabel;
            int suffix = 2;

            while (!usedLabels.add(label)) {
                label = baseLabel + "_" + suffix++;
            }

            labelMap.put(node.getId(), label);
        }

        return labelMap;
    }

    private boolean isSequentialChoice(List<Choice> choices) {
        return choices.size() == 1 && isBlank(choices.get(0).getChoiceText());
    }

    private String choiceMenuText(Choice choice, Node target) {
        if (!isBlank(choice.getChoiceText())) {
            return choice.getChoiceText();
        }
        return target == null || isBlank(target.getTitle()) ? "继续" : target.getTitle();
    }

    private void appendJump(StringBuilder script, Node target, Map<Long, String> labelMap, int indentSpaces) {
        script.append(" ".repeat(indentSpaces));
        String targetLabel = target == null || target.getId() == null ? null : labelMap.get(target.getId());
        if (targetLabel == null) {
            script.append("pass\n");
        } else {
            script.append("jump ").append(targetLabel).append("\n");
        }
    }

    private void appendBlock(Long projectId, StringBuilder script, Node.ContentBlock block) {
        switch (block.getType()) {
            case "scene":
                script.append("    scene ").append(defaultValue(block.getAssetKey(), "black"));
                appendTransition(script, block);
                script.append("\n");
                break;
            case "show":
                script.append("    show ").append(defaultValue(block.getAssetKey(), "character"));
                String portraitTransform = toPortraitTransform(block.getPosition(), block.getSpriteSize());
                if (portraitTransform != null) {
                    script.append(" at ").append(portraitTransform);
                }
                appendTransition(script, block);
                script.append("\n");
                break;
            case "hide":
                script.append("    hide ").append(defaultValue(block.getAssetKey(), defaultValue(block.getCharacterKey(), "character"))).append("\n");
                break;
            case "music":
                appendMusic(projectId, script, block);
                break;
            case "say":
                appendVoice(projectId, script, block);
                script.append("    ").append(safeIdentifier(block.getCharacterKey(), "narrator"))
                    .append(" \"").append(escape(block.getText(), "")).append("\"\n");
                break;
            case "narration":
                appendVoice(projectId, script, block);
                script.append("    \"").append(escape(block.getText(), "")).append("\"\n");
                break;
            default:
                break;
        }
    }

    private void appendTransition(StringBuilder script, Node.ContentBlock block) {
        if (block.getTransition() != null && !block.getTransition().isBlank()) {
            script.append(" with ").append(block.getTransition());
        }
    }

    private void appendCharacterDefinitions(StringBuilder script, Long projectId) {
        java.util.Set<String> defined = new java.util.LinkedHashSet<>();
        for (Character character : characterRepository.findByProjectId(projectId)) {
            String key = safeIdentifier(character.getCharacterKey(), "");
            if (key.isBlank() || "narrator".equals(key) || !defined.add(key)) {
                continue;
            }
            String name = character.getDisplayName() == null || character.getDisplayName().isBlank()
                ? character.getCharacterKey()
                : character.getDisplayName();
            script.append("define ")
                .append(key)
                .append(" = Character(\"")
                .append(escape(name, ""))
                .append("\")\n");
        }
        if (!defined.isEmpty()) {
            script.append("\n");
        }
    }

    private void appendMusicHelpers(StringBuilder script) {
        script.append("default ai_current_bgm = None\n\n")
            .append("init python:\n")
            .append("    def ai_play_music(track):\n")
            .append("        if store.ai_current_bgm != track:\n")
            .append("            renpy.music.play(track, channel=\"music\", loop=True)\n")
            .append("            store.ai_current_bgm = track\n\n")
            .append("    def ai_stop_music():\n")
            .append("        renpy.music.stop(channel=\"music\")\n")
            .append("        store.ai_current_bgm = None\n\n");
    }

    private String toPortraitTransform(String position, String spriteSize) {
        if (position == null || position.isBlank()) {
            position = "center";
        }
        String positionName;
        switch (position) {
            case "left":
                positionName = "left";
                break;
            case "right":
                positionName = "right";
                break;
            case "center":
            default:
                positionName = "center";
                break;
        }
        return "portrait_" + positionName + "_" + normalizeSpriteSize(spriteSize);
    }

    private String normalizeSpriteSize(String spriteSize) {
        if (spriteSize == null || spriteSize.isBlank()) {
            return "medium";
        }
        switch (spriteSize) {
            case "small":
            case "large":
                return spriteSize;
            case "medium":
            default:
                return "medium";
        }
    }

    private void appendVoice(Long projectId, StringBuilder script, Node.ContentBlock block) {
        String voicePath = resolveRenpyAudioPath(projectId, block.getVoiceAssetKey(), block.getVoiceFilePath());
        if (voicePath != null) {
            script.append("    voice \"").append(escape(voicePath, "")).append("\"\n");
        }
    }

    private void appendMusic(Long projectId, StringBuilder script, Node.ContentBlock block) {
        if ("stop".equals(block.getMusicAction())) {
            script.append("    $ ai_stop_music()\n");
            return;
        }
        String musicPath = resolveRenpyAudioPath(projectId, block.getAssetKey(), null);
        if (musicPath != null) {
            script.append("    $ ai_play_music(\"").append(escape(musicPath, "")).append("\")\n");
        }
    }

    private String resolveRenpyAudioPath(Long projectId, String assetKey, String filePath) {
        if (assetKey != null && !assetKey.isBlank()) {
            Asset asset = assetRepository.findByProjectIdAndAssetKey(projectId, assetKey);
            String extension = asset == null ? ".mp3" : getExtension(asset.getFilePath());
            return "audio/" + assetKey + extension;
        }
        if (filePath != null && !filePath.isBlank()) {
            return "audio/" + fileNameOf(filePath);
        }
        return null;
    }

    private String fileNameOf(String path) {
        String normalized = path.replace("\\", "/");
        int slash = normalized.lastIndexOf('/');
        return slash >= 0 ? normalized.substring(slash + 1) : normalized;
    }

    private String getExtension(String path) {
        if (path == null || path.isBlank()) return ".mp3";
        String fileName = fileNameOf(path);
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot) : ".mp3";
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String escape(String value, String fallback) {
        return defaultValue(value, fallback).replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String safeIdentifier(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String identifier = value.replaceAll("[^a-zA-Z0-9_]", "_");
        if (identifier.isBlank()) {
            return fallback;
        }
        if (java.lang.Character.isDigit(identifier.charAt(0))) {
            identifier = "_" + identifier;
        }
        return identifier;
    }
}
