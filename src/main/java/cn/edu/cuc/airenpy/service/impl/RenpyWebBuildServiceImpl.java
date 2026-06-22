package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Choice;
import cn.edu.cuc.airenpy.entity.Node;
import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.entity.GuiConfig;
import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.repository.CharacterRepository;
import cn.edu.cuc.airenpy.repository.ChoiceRepository;
import cn.edu.cuc.airenpy.repository.GuiConfigRepository;
import cn.edu.cuc.airenpy.repository.NodeRepository;
import cn.edu.cuc.airenpy.repository.ProjectRepository;
import cn.edu.cuc.airenpy.service.RenpyWebBuildService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RenpyWebBuildServiceImpl implements RenpyWebBuildService {

    private static final Logger log = LoggerFactory.getLogger(RenpyWebBuildServiceImpl.class);

    @Value("${renpy.sdk-path:D:/CommonFiles/renpy-8.5.3-sdk}")
    private String renpySdkPath;

    @Value("${renpy.build-dir:./data/renpy-builds}")
    private String buildDir;

    @Value("${renpy.output-dir:./data/renpy-web-output}")
    private String outputDir;

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private ChoiceRepository choiceRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private GuiConfigRepository guiConfigRepository;

    @Autowired
    private ProjectRepository projectRepository;

    // 存储构建状态: projectId -> status info
    private final ConcurrentHashMap<Long, Map<String, Object>> buildStatusMap = new ConcurrentHashMap<>();

    @Override
    public Map<String, Object> buildWebVersion(Long projectId) {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "BUILDING");
        status.put("message", "正在生成 Ren'Py 脚本...");
        status.put("previewUrl", null);
        buildStatusMap.put(projectId, status);

        // 使用线程池异步执行构建
        doBuildAsync(projectId);

        return status;
    }

    @Async("buildExecutor")
    public void doBuildAsync(Long projectId) {
        try {
            doBuild(projectId);
        } catch (Exception e) {
            log.error("构建失败: projectId={}", projectId, e);
            Map<String, Object> failed = new HashMap<>();
            failed.put("status", "FAILED");
            failed.put("message", "构建失败: " + e.getMessage());
            failed.put("previewUrl", null);
            buildStatusMap.put(projectId, failed);
        }
    }

    @Override
    public Map<String, Object> getBuildStatusInfo(Long projectId) {
        Map<String, Object> status = buildStatusMap.get(projectId);
        if (status == null) {
            Map<String, Object> none = new HashMap<>();
            none.put("status", "QUEUED");
            none.put("message", "等待构建...");
            none.put("previewUrl", null);
            return none;
        }
        return status;
    }

    private void doBuild(Long projectId) throws Exception {
        // 1. 创建项目构建目录
        String projectDir = buildDir + "/project-" + projectId;
        String gameDir = projectDir + "/game";
        clearDirectory(Path.of(projectDir));
        new File(gameDir).mkdirs();
        GuiConfig guiConfig = loadGuiConfig(projectId);
        String projectCoverImage = loadProjectCoverImage(projectId);

        // 2. 生成 Ren'Py 脚本
        updateStatus(projectId, "BUILDING", "正在生成 Ren'Py 脚本...");
        generateRenpyScript(projectId, gameDir);

        // 3. 生成 options.rpy（项目配置）
        generateOptionsRpy(projectId, guiConfig, gameDir);

        // 4. 生成标准 Ren'Py GUI 文件，并套用 GUI 设置
        generateGuiFiles(guiConfig, projectCoverImage, gameDir);

        // 5. 调用 Ren'Py SDK 构建 Web 版本
        updateStatus(projectId, "BUILDING", "正在调用 Ren'Py SDK 构建 Web 版本...");
        executeRenpyWebBuild(projectDir);

        // 6. 查找构建输出并拷贝到预览目录
        String previewPath = copyBuildOutput(projectId, projectDir);
        Map<String, Object> success = new HashMap<>();
        success.put("status", "SUCCESS");
        success.put("message", "构建完成");
        success.put("previewUrl", previewPath);
        buildStatusMap.put(projectId, success);
    }

    private GuiConfig loadGuiConfig(Long projectId) {
        GuiConfig config = guiConfigRepository.findByProjectId(projectId).orElseGet(GuiConfig::renpyDefault);
        config.fillMissingDefaults();
        return config;
    }

    private String loadProjectCoverImage(Long projectId) {
        return projectRepository.findById(projectId)
            .map(Project::getCoverImage)
            .filter(this::hasText)
            .orElse(null);
    }

    private void generateRenpyScript(Long projectId, String gameDir) throws IOException {
        List<Node> nodes = nodeRepository.findByProjectId(projectId);
        Map<Long, String> labelMap = createRenpyLabelMap(nodes);
        Set<String> imageKeys = copyImageAssets(projectId, gameDir);
        Map<String, String> audioFiles = copyAudioAssets(projectId, gameDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Auto-generated by AI Ren'Py Creator\n\n");
        appendMusicHelpers(sb);
        appendCharacterDefinitions(sb, projectId);

        if (labelMap.isEmpty()) {
            sb.append("label start:\n");
            sb.append("    return\n\n");
        } else {
            sb.append("label start:\n");
            sb.append("    jump ").append(labelMap.values().iterator().next()).append("\n\n");
        }

        for (Node node : nodes) {
            sb.append("label ").append(labelMap.get(node.getId())).append(":\n");
            
            // 处理内容块
            if (node.getBlocks() != null) {
                for (Node.ContentBlock block : node.getBlocks()) {
                    switch (block.getType()) {
                        case "scene":
                            // 只引用真实存在的背景图，缺图时回退为黑屏，避免 Ren'Py 占位图水印
                            String sceneKey = imageKeys.contains(block.getAssetKey()) ? block.getAssetKey() : "black";
                            sb.append("    scene ").append(sceneKey);
                            if (block.getTransition() != null) {
                                sb.append(" with ").append(block.getTransition());
                            }
                            sb.append("\n");
                            break;
                        case "show":
                            // 缺少对应立绘资源时跳过 show，避免出现占位图（巨大的图名水印）
                            if (!imageKeys.contains(block.getAssetKey())) {
                                break;
                            }
                            sb.append("    show ").append(block.getAssetKey());
                            String portraitTransform = toPortraitTransform(block.getPosition(), block.getSpriteSize());
                            if (portraitTransform != null) {
                                sb.append(" at ").append(portraitTransform);
                            }
                            if (block.getTransition() != null) {
                                sb.append(" with ").append(block.getTransition());
                            }
                            sb.append("\n");
                            break;
                        case "hide":
                            // 没有对应立绘就无需 hide
                            if (!imageKeys.contains(block.getAssetKey())) {
                                break;
                            }
                            sb.append("    hide ").append(block.getAssetKey());
                            sb.append("\n");
                            break;
                        case "music":
                            appendMusicLine(sb, block, audioFiles);
                            break;
                        case "say":
                            String charKey = safeIdentifier(block.getCharacterKey(), "narrator");
                            String text = block.getText() != null ? block.getText().replace("\"", "\\\"") : "";
                            appendVoiceLine(sb, block, audioFiles);
                            sb.append("    ").append(charKey).append(" \"").append(text).append("\"\n");
                            break;
                        case "narration":
                            String narText = block.getText() != null ? block.getText().replace("\"", "\\\"") : "";
                            appendVoiceLine(sb, block, audioFiles);
                            sb.append("    \"").append(narText).append("\"\n");
                            break;
                    }
                }
            }

            // 处理分支选项
            List<Choice> choices = choiceRepository.findBySourceNodeId(node.getId());
            if (!choices.isEmpty()) {
                if (isSequentialChoice(choices)) {
                    appendChoiceJump(sb, choices.get(0), labelMap, 4);
                } else {
                    sb.append("    menu:\n");
                    for (Choice choice : choices) {
                        Node targetNode = resolveChoiceTarget(choice);
                        String choiceText = choiceMenuText(choice, targetNode);
                        sb.append("        \"").append(escapeRenpyString(choiceText)).append("\":\n");
                        appendChoiceJump(sb, targetNode, labelMap, 12);
                    }
                }
            } else if ("ending".equals(node.getNodeType())) {
                sb.append("    return\n");
            }
            sb.append("\n");
        }

        Files.writeString(Path.of(gameDir, "script.rpy"), sb.toString());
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

    private String choiceMenuText(Choice choice, Node targetNode) {
        if (!isBlank(choice.getChoiceText())) {
            return choice.getChoiceText();
        }
        return targetNode == null || isBlank(targetNode.getTitle()) ? "继续" : targetNode.getTitle();
    }

    private void appendChoiceJump(StringBuilder sb, Choice choice, Map<Long, String> labelMap, int indentSpaces) {
        appendChoiceJump(sb, resolveChoiceTarget(choice), labelMap, indentSpaces);
    }

    private void appendChoiceJump(StringBuilder sb, Node targetNode, Map<Long, String> labelMap, int indentSpaces) {
        sb.append(" ".repeat(indentSpaces));
        String targetLabel = targetNode == null || targetNode.getId() == null ? null : labelMap.get(targetNode.getId());
        if (targetLabel != null) {
            sb.append("jump ").append(targetLabel).append("\n");
        } else {
            sb.append("pass\n");
        }
    }

    private Node resolveChoiceTarget(Choice choice) {
        if (choice.getTargetNodeId() == null) {
            return null;
        }
        return nodeRepository.findById(choice.getTargetNodeId()).orElse(null);
    }

    private void appendCharacterDefinitions(StringBuilder sb, Long projectId) {
        Set<String> defined = new LinkedHashSet<>();
        for (Character character : characterRepository.findByProjectId(projectId)) {
            String key = safeIdentifier(character.getCharacterKey(), "");
            if (key.isBlank() || "narrator".equals(key) || !defined.add(key)) {
                continue;
            }
            String name = character.getDisplayName() == null || character.getDisplayName().isBlank()
                ? character.getCharacterKey()
                : character.getDisplayName();
            sb.append("define ")
                .append(key)
                .append(" = Character(\"")
                .append(escapeRenpyString(name))
                .append("\")\n");
        }
        if (!defined.isEmpty()) {
            sb.append("\n");
        }
    }

    private void appendMusicHelpers(StringBuilder sb) {
        sb.append("default ai_current_bgm = None\n\n")
            .append("init python:\n")
            .append("    def ai_play_music(track):\n")
            .append("        if store.ai_current_bgm != track:\n")
            .append("            renpy.music.play(track, channel=\"music\", loop=True, relative_volume=0.35)\n")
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

    private Set<String> copyImageAssets(Long projectId, String gameDir) throws IOException {
        Path imageDir = Path.of(gameDir, "images");
        clearDirectory(imageDir);
        Files.createDirectories(imageDir);

        Set<String> definedKeys = new HashSet<>();
        StringBuilder definitions = new StringBuilder();
        definitions.append("# Auto-generated image definitions\n\n");
        for (Asset asset : assetRepository.findByProjectId(projectId)) {
            if (!isImageAsset(asset)) {
                continue;
            }
            Path source = resolveUploadPath(asset.getFilePath());
            if (!Files.exists(source)) {
                continue;
            }
            String fileName = safeFileName(asset.getAssetKey())
                + ("characterSprite".equals(asset.getAssetType()) ? ".png" : getImageExtension(source.getFileName().toString()));
            Path target = imageDir.resolve(fileName);
            if ("characterSprite".equals(asset.getAssetType())) {
                writeCharacterSprite(source, target);
            } else {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            appendImageDefinition(definitions, asset, fileName);
            definedKeys.add(asset.getAssetKey());
        }
        Files.writeString(Path.of(gameDir, "images.rpy"), definitions.toString());
        return definedKeys;
    }

    private void writeCharacterSprite(Path source, Path target) throws IOException {
        BufferedImage image = ImageIO.read(source.toFile());
        if (image == null) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }

        BufferedImage transparent = removeCheckerboardBackground(image);
        if (transparent == null) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }
        ImageIO.write(transparent, "png", target.toFile());
    }

    private BufferedImage removeCheckerboardBackground(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width < 16 || height < 16) {
            return null;
        }

        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                output.setRGB(x, y, source.getRGB(x, y));
            }
        }

        boolean[] visited = new boolean[width * height];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        for (int x = 0; x < width; x++) {
            enqueueCheckerPixel(source, visited, queue, x, 0, width);
            enqueueCheckerPixel(source, visited, queue, x, height - 1, width);
        }
        for (int y = 0; y < height; y++) {
            enqueueCheckerPixel(source, visited, queue, 0, y, width);
            enqueueCheckerPixel(source, visited, queue, width - 1, y, width);
        }

        int transparentCount = 0;
        int[][] directions = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
        };
        while (!queue.isEmpty()) {
            int[] point = queue.removeFirst();
            int x = point[0];
            int y = point[1];
            output.setRGB(x, y, 0x00000000);
            transparentCount++;

            for (int[] direction : directions) {
                int nx = x + direction[0];
                int ny = y + direction[1];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    enqueueCheckerPixel(source, visited, queue, nx, ny, width);
                }
            }
        }

        double transparentRatio = transparentCount / (double) (width * height);
        return transparentRatio > 0.08 ? output : null;
    }

    private void enqueueCheckerPixel(BufferedImage source, boolean[] visited, ArrayDeque<int[]> queue, int x, int y, int width) {
        int index = y * width + x;
        if (visited[index]) {
            return;
        }
        visited[index] = true;
        if (looksLikeCheckerColor(new Color(source.getRGB(x, y), true))) {
            queue.addLast(new int[] { x, y });
        }
    }

    private boolean looksLikeCheckerColor(Color color) {
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int spread = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
        int brightness = (r + g + b) / 3;
        return color.getAlpha() > 220 && spread < 14 && brightness >= 145 && brightness <= 255;
    }

    private void appendImageDefinition(StringBuilder definitions, Asset asset, String fileName) {
        definitions.append("image ").append(asset.getAssetKey()).append(" = ");
        String path = "images/" + fileName.replace("\"", "\\\"");
        if ("background".equals(asset.getAssetType())) {
            definitions
                .append("im.Scale(\"")
                .append(path)
                .append("\", 1280, 720)");
        } else {
            definitions.append("\"").append(path).append("\"");
        }
        definitions.append("\n");
    }

    private boolean isImageAsset(Asset asset) {
        if (asset.getAssetKey() == null || asset.getAssetKey().isBlank() || asset.getFilePath() == null || asset.getFilePath().isBlank()) {
            return false;
        }
        return "background".equals(asset.getAssetType())
                || "characterSprite".equals(asset.getAssetType())
                || "otherImage".equals(asset.getAssetType());
    }

    private Map<String, String> copyAudioAssets(Long projectId, String gameDir) throws IOException {
        Map<String, String> audioFiles = new HashMap<>();
        Path audioDir = Path.of(gameDir, "audio");
        clearDirectory(audioDir);
        Files.createDirectories(audioDir);
        for (Asset asset : assetRepository.findByProjectId(projectId)) {
            if (!"audio".equals(asset.getAssetType()) || asset.getFilePath() == null || asset.getAssetKey() == null) {
                continue;
            }
            Path source = resolveUploadPath(asset.getFilePath());
            if (!Files.exists(source)) {
                continue;
            }
            String fileName = asset.getAssetKey() + getExtension(source.getFileName().toString());
            Files.copy(source, audioDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            String relativePath = "audio/" + fileName;
            audioFiles.put(asset.getAssetKey(), relativePath);
            audioFiles.put(asset.getFilePath(), relativePath);
        }
        return audioFiles;
    }

    private void appendMusicLine(StringBuilder sb, Node.ContentBlock block, Map<String, String> audioFiles) {
        if ("stop".equals(block.getMusicAction())) {
            sb.append("    $ ai_stop_music()\n");
            return;
        }
        String file = resolveAudioFile(block.getAssetKey(), null, audioFiles);
        if (file != null) {
            sb.append("    $ ai_play_music(\"").append(file.replace("\\", "\\\\").replace("\"", "\\\"")).append("\")\n");
        }
    }

    private void appendVoiceLine(StringBuilder sb, Node.ContentBlock block, Map<String, String> audioFiles) {
        String file = resolveAudioFile(block.getVoiceAssetKey(), block.getVoiceFilePath(), audioFiles);
        if (file != null) {
            sb.append("    voice \"").append(file.replace("\"", "\\\"")).append("\"\n");
        } else if (hasVoiceReference(block)) {
            throw new IllegalStateException("内容块已标记生成语音，但构建时未找到音频文件: " + describeVoiceReference(block));
        }
    }

    private String resolveAudioFile(String assetKey, String filePath, Map<String, String> audioFiles) {
        String file = null;
        if (assetKey != null && !assetKey.isBlank()) {
            file = audioFiles.get(assetKey);
        }
        if (file == null && filePath != null && !filePath.isBlank()) {
            file = audioFiles.get(filePath);
        }
        return file;
    }

    private boolean hasVoiceReference(Node.ContentBlock block) {
        return (block.getVoiceAssetKey() != null && !block.getVoiceAssetKey().isBlank())
                || (block.getVoiceFilePath() != null && !block.getVoiceFilePath().isBlank());
    }

    private String describeVoiceReference(Node.ContentBlock block) {
        if (block.getVoiceAssetKey() != null && !block.getVoiceAssetKey().isBlank()) {
            return block.getVoiceAssetKey();
        }
        return block.getVoiceFilePath();
    }

    private Path resolveUploadPath(String filePath) {
        String normalized = filePath.replace("\\", "/");
        if (normalized.startsWith("/uploads/")) {
            normalized = normalized.substring("/uploads/".length());
        }
        return Path.of(uploadDir).resolve(normalized).normalize();
    }

    private String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot) : ".mp3";
    }

    private String getImageExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot) : ".png";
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

    private String escapeRenpyString(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String safeFileName(String value) {
        return value == null ? "asset" : value.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    private void clearDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        try (var stream = Files.walk(directory)) {
            Iterator<Path> iterator = stream
                .sorted(Comparator.reverseOrder())
                .iterator();
            while (iterator.hasNext()) {
                Path path = iterator.next();
                if (!path.equals(directory)) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private void generateOptionsRpy(Long projectId, GuiConfig guiConfig, String gameDir) throws IOException {
        String projectName = projectRepository.findById(projectId)
            .map(Project::getName)
            .filter(this::hasText)
            .orElse("AI Visual Novel Project " + projectId);
        String options =
                "define config.name = \"" + escapeRenpyString(projectName) + "\"\n" +
                "define config.version = \"" + escapeRenpyString(guiConfig.getGameVersion()) + "\"\n" +
                "define build.name = \"ai_visual_novel_project_" + projectId + "\"\n" +
                "define config.save_directory = \"ai_visual_novel_project_" + projectId + "\"\n" +
                "define config.screen_width = 1280\n" +
                "define config.screen_height = 720\n" +
                "define gui.show_name = " + renpyBool(guiConfig.getShowGameTitle()) + "\n" +
                "define config.has_sound = " + renpyBool(guiConfig.getEnableSound()) + "\n" +
                "define config.has_music = True\n" +
                "define config.has_voice = " + renpyBool(guiConfig.getEnableVoice()) + "\n" +
                "define config.default_music_volume = 0.35\n" +
                "define config.default_voice_volume = 1.0\n" +
                "define config.default_sfx_volume = 0.8\n" +
                "define config.main_menu_music = None\n\n" +
                portraitTransformDefinitions();
        Files.writeString(Path.of(gameDir, "options.rpy"), options);
    }

    private String portraitTransformDefinitions() {
        StringBuilder sb = new StringBuilder();
        Map<String, String> xPositions = new LinkedHashMap<>();
        xPositions.put("left", "0.22");
        xPositions.put("center", "0.5");
        xPositions.put("right", "0.78");

        Map<String, Integer> targetHeights = new LinkedHashMap<>();
        targetHeights.put("small", 360);
        targetHeights.put("medium", 480);
        targetHeights.put("large", 600);

        for (Map.Entry<String, String> position : xPositions.entrySet()) {
            for (Map.Entry<String, Integer> targetHeight : targetHeights.entrySet()) {
                sb.append("transform portrait_")
                    .append(position.getKey())
                    .append("_")
                    .append(targetHeight.getKey())
                    .append(":\n")
                    .append("    xpos ")
                    .append(position.getValue())
                    .append("\n")
                    .append("    xanchor 0.5\n")
                    .append("    ypos 1.0\n")
                    .append("    yanchor 1.0\n")
                    .append("    fit \"contain\"\n")
                    .append("    ysize ")
                    .append(targetHeight.getValue())
                    .append("\n\n");
            }
        }
        return sb.toString();
    }

    private String renpyBool(Boolean value) {
        return Boolean.FALSE.equals(value) ? "False" : "True";
    }

    private void generateGuiFiles(GuiConfig guiConfig, String projectCoverImage, String gameDir) throws IOException {
        copyStandardGuiFiles(gameDir);
        Map<String, String> customImages = copyGuiConfigImages(guiConfig, projectCoverImage, gameDir);
        String bundledFont = copyChineseFont(gameDir);
        writeGuiOverrides(guiConfig, customImages, bundledFont, gameDir);
    }

    private void copyStandardGuiFiles(String gameDir) throws IOException {
        Path sdkGameDir = findSdkTemplateGameDir();
        if (sdkGameDir == null) {
            throw new IOException("未找到 Ren'Py SDK 标准 GUI 模板，请检查 SDK 路径: " + renpySdkPath);
        }

        copyIfExists(sdkGameDir.resolve("screens.rpy"), Path.of(gameDir, "screens.rpy"));
        copyIfExists(sdkGameDir.resolve("gui.rpy"), Path.of(gameDir, "gui.rpy"));
        copyIfExists(sdkGameDir.resolve("guisupport.rpy"), Path.of(gameDir, "guisupport.rpy"));

        Path guiSource = sdkGameDir.resolve("gui");
        Path guiTarget = Path.of(gameDir, "gui");
        if (Files.exists(guiSource)) {
            clearDirectory(guiTarget);
            Files.createDirectories(guiTarget);
            copyDirectory(guiSource, guiTarget);
        }
    }

    private Path findSdkTemplateGameDir() {
        List<Path> candidates = List.of(
            Path.of(renpySdkPath, "gui", "game"),
            Path.of(renpySdkPath, "the_question", "game"),
            Path.of(renpySdkPath, "tutorial", "game")
        );
        for (Path candidate : candidates) {
            if (Files.exists(candidate.resolve("screens.rpy"))
                    && Files.exists(candidate.resolve("gui.rpy"))
                    && Files.exists(candidate.resolve("gui"))) {
                return candidate;
            }
        }
        return null;
    }

    private void copyIfExists(Path source, Path target) throws IOException {
        if (!Files.exists(source)) {
            return;
        }
        Files.createDirectories(target.getParent());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private Map<String, String> copyGuiConfigImages(GuiConfig config, String projectCoverImage, String gameDir) throws IOException {
        Map<String, String> images = new HashMap<>();
        copyGuiConfigImage(firstText(config.getMainMenuBg(), projectCoverImage), "main_menu_bg", gameDir, images);
        copyGuiConfigImage(config.getDialogBoxImage(), "dialog_box", gameDir, images);
        copyGuiConfigImage(config.getNameplateImage(), "nameplate", gameDir, images);
        return images;
    }

    private void copyGuiConfigImage(String filePath, String key, String gameDir, Map<String, String> images) throws IOException {
        if (!hasText(filePath)) {
            return;
        }

        Path source = resolveUploadPath(filePath);
        if (!Files.exists(source)) {
            return;
        }

        String fileName = key + getImageExtension(source.getFileName().toString());
        Path targetDir = Path.of(gameDir, "gui", "custom");
        Files.createDirectories(targetDir);
        Path target = targetDir.resolve(fileName);
        if ("main_menu_bg".equals(key)) {
            writeCoverImage(source, target);
        } else {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
        images.put(key, "gui/custom/" + fileName);
    }

    private void writeCoverImage(Path source, Path target) throws IOException {
        BufferedImage image = ImageIO.read(source.toFile());
        if (image == null) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }

        int targetWidth = 1280;
        int targetHeight = 720;
        double scale = Math.max(targetWidth / (double) image.getWidth(), targetHeight / (double) image.getHeight());
        int scaledWidth = (int) Math.ceil(image.getWidth() * scale);
        int scaledHeight = (int) Math.ceil(image.getHeight() * scale);
        int x = (targetWidth - scaledWidth) / 2;
        int y = (targetHeight - scaledHeight) / 2;

        BufferedImage output = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = output.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(image, x, y, scaledWidth, scaledHeight, null);
        graphics.dispose();

        ImageIO.write(output, "png", target.toFile());
    }

    private String firstText(String primary, String fallback) {
        return hasText(primary) ? primary : fallback;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String copyChineseFont(String gameDir) throws IOException {
        List<Path> candidates = List.of(
            Path.of("C:/Windows/Fonts/NotoSansSC-VF.ttf"),
            Path.of("C:/Windows/Fonts/simhei.ttf"),
            Path.of("C:/Windows/Fonts/msyh.ttc"),
            Path.of("C:/Windows/Fonts/simsun.ttc")
        );

        for (Path source : candidates) {
            if (!Files.exists(source)) {
                continue;
            }
            Path targetDir = Path.of(gameDir, "fonts");
            Files.createDirectories(targetDir);
            String targetName = "chinese" + getExtension(source.getFileName().toString());
            Files.copy(source, targetDir.resolve(targetName), StandardCopyOption.REPLACE_EXISTING);
            return "fonts/" + targetName;
        }

        return "DejaVuSans.ttf";
    }

    private void writeGuiOverrides(GuiConfig config, Map<String, String> customImages, String bundledFont, String gameDir) throws IOException {
        String themeColor = normalizeHexColor(config.getThemeColor(), GuiConfig.DEFAULT_THEME_COLOR);
        String textColor = normalizeHexColor(config.getTextColor(), GuiConfig.DEFAULT_TEXT_COLOR);
        String nameplateColor = normalizeHexColor(config.getNameplateColor(), GuiConfig.DEFAULT_NAMEPLATE_COLOR);
        String dialogBorderColor = normalizeHexColor(config.getDialogBorderColor(), GuiConfig.DEFAULT_DIALOG_BORDER_COLOR);
        String dialogBgColor = rgbaToHex(config.getDialogBgColor(), "#000000a6");
        int fontSize = valueOrDefault(config.getFontSize(), GuiConfig.DEFAULT_FONT_SIZE);
        int nameplateFontSize = valueOrDefault(config.getNameplateFontSize(), GuiConfig.DEFAULT_NAMEPLATE_FONT_SIZE);
        String fontFile = mapFontFamily(config.getFontFamily(), bundledFont);

        StringBuilder overrides = new StringBuilder();
        overrides.append("# Auto-generated GUI overrides by AI Ren'Py Creator\n\n");
        overrides.append("define gui.accent_color = \"").append(themeColor).append("\"\n");
        overrides.append("define gui.hover_color = \"").append(themeColor).append("\"\n");
        overrides.append("define gui.selected_color = \"").append(textColor).append("\"\n");
        overrides.append("define gui.text_color = \"").append(textColor).append("\"\n");
        overrides.append("define gui.interface_text_color = \"").append(textColor).append("\"\n");
        overrides.append("define gui.main_menu_text_color = \"").append(textColor).append("\"\n");
        overrides.append("define gui.text_font = \"").append(fontFile).append("\"\n");
        overrides.append("define gui.name_text_font = \"").append(fontFile).append("\"\n");
        overrides.append("define gui.interface_text_font = \"").append(fontFile).append("\"\n");
        overrides.append("define gui.button_text_font = \"").append(fontFile).append("\"\n");
        overrides.append("define gui.choice_button_text_font = \"").append(fontFile).append("\"\n");
        overrides.append("define gui.text_size = ").append(fontSize).append("\n");
        overrides.append("define gui.name_text_size = ").append(nameplateFontSize).append("\n");
        overrides.append("define gui.interface_text_size = ").append(Math.max(18, fontSize)).append("\n");
        overrides.append("define gui.label_text_size = ").append(Math.max(22, fontSize + 2)).append("\n");
        overrides.append("define gui.title_text_size = 50\n");

        if (customImages.containsKey("main_menu_bg")) {
            overrides.append("define gui.main_menu_background = \"").append(customImages.get("main_menu_bg")).append("\"\n");
            overrides.append("define gui.game_menu_background = \"").append(customImages.get("main_menu_bg")).append("\"\n");
        }

        overrides.append("\nstyle window:\n");
        overrides.append("    background ");
        if (customImages.containsKey("dialog_box")) {
            overrides.append("Frame(\"").append(customImages.get("dialog_box")).append("\", 0, 0)\n");
        } else {
            overrides.append("Solid(\"").append(dialogBgColor).append("\")\n");
        }
        overrides.append("    left_padding 48\n");
        overrides.append("    right_padding 48\n");
        overrides.append("    top_padding 18\n");
        overrides.append("    bottom_padding 18\n");
        overrides.append("\nstyle namebox:\n");
        overrides.append("    background ");
        if (customImages.containsKey("nameplate")) {
            overrides.append("Frame(\"").append(customImages.get("nameplate")).append("\", 8, 8)\n");
        } else {
            overrides.append("Solid(\"").append(nameplateColor).append("\")\n");
        }
        overrides.append("    padding (18, 6, 18, 6)\n");
        overrides.append("\nstyle say_label:\n");
        overrides.append("    color \"").append(textColor).append("\"\n");
        overrides.append("\nstyle say_dialogue:\n");
        overrides.append("    color \"").append(textColor).append("\"\n");
        overrides.append("\nstyle choice_button:\n");
        overrides.append("    background Solid(\"").append(dialogBgColor).append("\")\n");
        overrides.append("    hover_background Solid(\"").append(themeColor).append("\")\n");
        overrides.append("\nstyle choice_button_text:\n");
        overrides.append("    color \"").append(textColor).append("\"\n");
        overrides.append("    hover_color \"").append(textColor).append("\"\n");
        overrides.append("\nstyle navigation_button_text:\n");
        overrides.append("    color \"").append(textColor).append("\"\n");
        overrides.append("    hover_color \"").append(themeColor).append("\"\n");
        overrides.append("\nstyle frame:\n");
        overrides.append("    background Solid(\"").append(dialogBorderColor).append("\")\n");

        Files.writeString(Path.of(gameDir, "z_ai_gui_overrides.rpy"), overrides.toString());
    }

    private int valueOrDefault(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    private String mapFontFamily(String fontFamily, String bundledFont) {
        if (fontFamily == null || fontFamily.isBlank()) {
            return bundledFont;
        }
        switch (fontFamily) {
            case "DejaVuSans":
            case "DejaVuSans.ttf":
                return bundledFont;
            case "Noto Sans SC":
            case "Source Han Sans":
            case "Microsoft YaHei":
            case "SimHei":
            case "NotoSansCJK":
            case "NotoSansCJK.ttf":
                return bundledFont;
            default:
                return bundledFont;
        }
    }

    private String normalizeHexColor(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.matches("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) {
            return trimmed;
        }
        return fallback;
    }

    private String rgbaToHex(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.matches("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) {
            return trimmed;
        }
        if (!trimmed.startsWith("rgba(") || !trimmed.endsWith(")")) {
            return fallback;
        }

        try {
            String[] parts = trimmed.substring(5, trimmed.length() - 1).split(",");
            int r = clampColor(Integer.parseInt(parts[0].trim()));
            int g = clampColor(Integer.parseInt(parts[1].trim()));
            int b = clampColor(Integer.parseInt(parts[2].trim()));
            double alpha = parts.length > 3 ? Double.parseDouble(parts[3].trim()) : 1.0;
            int a = clampColor((int) Math.round(Math.max(0, Math.min(1, alpha)) * 255));
            return String.format("#%02x%02x%02x%02x", r, g, b, a);
        } catch (Exception e) {
            return fallback;
        }
    }

    private int clampColor(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private void executeRenpyWebBuild(String projectDir) throws IOException, InterruptedException {
        Path sdkDir = Path.of(renpySdkPath).toAbsolutePath().normalize();
        Path projectPath = Path.of(projectDir).toAbsolutePath().normalize();
        Path renpyExe = sdkDir.resolve("renpy.exe");

        if (!Files.isDirectory(sdkDir)) {
            throw new IOException("Ren'Py SDK 目录不存在: " + sdkDir);
        }
        if (!Files.isRegularFile(renpyExe)) {
            throw new IOException("未找到 Ren'Py 可执行文件: " + renpyExe);
        }
        if (!Files.isDirectory(projectPath.resolve("game"))) {
            throw new IOException("Ren'Py 项目目录不完整，缺少 game 目录: " + projectPath);
        }

        // renpy.exe 的工作目录在 SDK 下，因此项目路径必须传绝对路径。
        BuildCommandResult compileResult = runCommand(
            List.of(renpyExe.toString(), projectPath.toString(), "compile"),
            sdkDir,
            "[Ren'Py Compile]"
        );
        if (compileResult.exitCode() != 0) {
            throw new IOException("Ren'Py 编译失败，退出码 " + compileResult.exitCode() + ": " + summarizeProcessOutput(compileResult.output()));
        }

        buildUsingRenpyWebBuild(projectPath, sdkDir);
    }

    private BuildCommandResult runCommand(List<String> command, Path workingDirectory, String logPrefix) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workingDirectory.toFile());
        pb.redirectErrorStream(true);
        Process process = pb.start();
        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
                System.out.println(logPrefix + " " + line);
            }
        }

        int exitCode = process.waitFor();
        return new BuildCommandResult(exitCode, output.toString());
    }

    private String summarizeProcessOutput(String output) {
        if (output == null || output.isBlank()) {
            return "无输出日志";
        }

        String[] lines = output.strip().split("\\R");
        int start = Math.max(0, lines.length - 12);
        String summary = String.join(" | ", Arrays.copyOfRange(lines, start, lines.length));
        return summary.length() > 900 ? summary.substring(summary.length() - 900) : summary;
    }

    private record BuildCommandResult(int exitCode, String output) {
    }

    private void buildUsingRenpyWebBuild(Path projectDir, Path sdkDir) throws IOException, InterruptedException {
        Path pythonExe = sdkDir.resolve(Path.of("lib", "py3-windows-x86_64", "python.exe"));
        Path renpyPy = sdkDir.resolve("renpy.py");
        Path webBuildDir = projectDir.resolve("web-build");

        if (!Files.isRegularFile(pythonExe)) {
            throw new IOException("未找到 Ren'Py 内置 Python: " + pythonExe);
        }
        if (!Files.isRegularFile(renpyPy)) {
            throw new IOException("未找到 Ren'Py 启动脚本: " + renpyPy);
        }

        BuildCommandResult webBuildResult = runCommand(
            List.of(
                pythonExe.toString(),
                renpyPy.toString(),
                "launcher",
                "web_build",
                projectDir.toString(),
                "--destination",
                webBuildDir.toString()
            ),
            sdkDir,
            "[Ren'Py Web Build]"
        );
        if (webBuildResult.exitCode() != 0) {
            throw new IOException("Ren'Py Web 构建失败，退出码 " + webBuildResult.exitCode() + ": " + summarizeProcessOutput(webBuildResult.output()));
        }
        if (!Files.isRegularFile(webBuildDir.resolve("index.html"))) {
            throw new IOException("Ren'Py Web 构建产物缺少 index.html: " + webBuildDir);
        }
        if (!Files.isRegularFile(webBuildDir.resolve("game.zip"))) {
            throw new IOException("Ren'Py Web 构建产物缺少 game.zip: " + webBuildDir);
        }

        System.out.println("[Ren'Py Build] Web build completed at: " + webBuildDir);
    }

    private String copyBuildOutput(Long projectId, String projectDir) throws IOException {
        String webOutputDir = outputDir + "/project-" + projectId;
        Path webOutputPath = Path.of(webOutputDir);
        clearDirectory(webOutputPath);
        Files.createDirectories(webOutputPath);

        // 从 web-build 目录拷贝到预览目录
        File buildOutput = new File(projectDir + "/web-build");
        if (buildOutput.exists() && buildOutput.isDirectory()) {
            copyDirectory(buildOutput.toPath(), webOutputPath);
        }

        return "/renpy-preview/project-" + projectId + "/index.html";
    }

    private void copyDirectory(Path source, Path target) throws IOException {
        Files.walk(source).forEach(s -> {
            try {
                Path dest = target.resolve(source.relativize(s));
                if (Files.isDirectory(s)) {
                    Files.createDirectories(dest);
                } else {
                    Files.copy(s, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    private void updateStatus(Long projectId, String status, String message) {
        Map<String, Object> info = new HashMap<>();
        info.put("status", status);
        info.put("message", message);
        info.put("previewUrl", null);
        buildStatusMap.put(projectId, info);
    }
}
