package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.service.CharacterService;
import cn.edu.cuc.airenpy.service.VoiceSynthesisService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class CharacterController {

    private static final String DASHSCOPE_API_BASE = "https://dashscope.aliyuncs.com/api/v1";
    private static final int MAX_POLL_ATTEMPTS = 30;
    private static final Pattern EXPRESSION_SHEET_INDEX_PATTERN = Pattern.compile("_expression_sheet_(\\d+)_");
    private static final Map<String, String> EXPRESSION_PROMPTS = Map.ofEntries(
        Map.entry("微笑", "gentle smile"),
        Map.entry("憋笑", "holding back laughter, suppressed smile"),
        Map.entry("认真", "serious focused expression"),
        Map.entry("无奈", "helpless resigned expression"),
        Map.entry("笑容灿烂", "bright cheerful smile"),
        Map.entry("疑惑", "confused questioning expression"),
        Map.entry("脸红", "blushing shy expression"),
        Map.entry("好奇", "curious interested expression"),
        Map.entry("得意", "proud smug expression"),
        Map.entry("若有所思", "thoughtful contemplative expression"),
        Map.entry("惊讶", "surprised expression"),
        Map.entry("尴尬", "awkward embarrassed expression"),
        Map.entry("愣住", "stunned frozen expression"),
        Map.entry("期待", "expectant hopeful expression"),
        Map.entry("害羞", "shy bashful expression"),
        Map.entry("神秘微笑", "mysterious subtle smile"),
        Map.entry("意外", "unexpected startled expression")
    );
    private static final Map<String, String> EXPRESSION_KEYS = Map.ofEntries(
        Map.entry("微笑", "smile"),
        Map.entry("憋笑", "hold_laugh"),
        Map.entry("认真", "serious"),
        Map.entry("无奈", "helpless"),
        Map.entry("笑容灿烂", "bright_smile"),
        Map.entry("疑惑", "confused"),
        Map.entry("脸红", "blush"),
        Map.entry("好奇", "curious"),
        Map.entry("得意", "proud"),
        Map.entry("若有所思", "thoughtful"),
        Map.entry("惊讶", "surprised"),
        Map.entry("尴尬", "awkward"),
        Map.entry("愣住", "stunned"),
        Map.entry("期待", "expectant"),
        Map.entry("害羞", "shy"),
        Map.entry("神秘微笑", "mysterious_smile"),
        Map.entry("意外", "startled")
    );

    @Autowired
    private CharacterService characterService;

    @Autowired
    private VoiceSynthesisService voiceSynthesisService;

    @Autowired
    private AssetRepository assetRepository;

    @Value("${dashscope.api-key:${DASHSCOPE_API_KEY:}}")
    private String dashScopeApiKey;

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @GetMapping("/characters/project/{projectId}")
    public ResponseEntity<?> getCharacters(@PathVariable Long projectId) {
        List<Character> characters = characterService.findByProjectId(projectId);
        return ResponseEntity.ok(characters);
    }

    @PostMapping("/characters")
    public ResponseEntity<?> createCharacter(@RequestBody Character character) {
        Character saved = characterService.create(character.getProjectId(), character);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/characters/{id}")
    public ResponseEntity<?> updateCharacter(@PathVariable Long id, @RequestBody Character character) {
        Character updated = characterService.update(id, character);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/characters/{id}")
    public ResponseEntity<?> deleteCharacter(@PathVariable Long id) {
        characterService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PostMapping("/characters/{id}/generate-sprite")
    public ResponseEntity<?> generateSprite(@PathVariable Long id) {
        Character character = characterService.findById(id);
        if (character == null) {
            return ResponseEntity.status(404).body(Map.of("error", "角色不存在"));
        }

        String assetKey = character.getCharacterKey() + "_normal";
        Asset asset = assetRepository.findByProjectIdAndAssetKey(character.getProjectId(), assetKey);
        if (asset == null) {
            asset = new Asset();
            asset.setProjectId(character.getProjectId());
            asset.setAssetKey(assetKey);
            asset.setAssetName(character.getDisplayName() + " 默认立绘");
            asset.setAssetType("characterSprite");
        }
        asset.setPrompt(buildSpritePrompt(character));
        if (asset.getFilePath() == null || asset.getFilePath().isBlank()) {
            asset.setFilePath("/uploads/generated/sprite.png");
        }
        Asset saved = assetRepository.save(asset);
        return ResponseEntity.ok(Map.of(
            "imageUrl", saved.getFilePath(),
            "asset", saved,
            "message", "立绘 Prompt 已生成"
        ));
    }

    @PostMapping("/characters/{id}/generate-voice")
    public ResponseEntity<?> generateVoice(@PathVariable Long id) {
        try {
            Character character = voiceSynthesisService.generateCharacterVoice(id);
            return ResponseEntity.ok(character);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/characters/{id}/generate-expression-sheet")
    public ResponseEntity<?> generateExpressionSheet(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> request) {
        try {
            Character character = characterService.findById(id);
            if (character == null) {
                return ResponseEntity.status(404).body(Map.of("error", "角色不存在"));
            }

            List<String> expressions = parseSplitExpressions(request);
            if (expressions.isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "请至少提供一个表情"));
            }

            boolean overwrite = request != null && Boolean.TRUE.equals(request.get("overwrite"));
            String model = request == null ? "wan2.7-image" : text(request.get("model"), "wan2.7-image");
            String size = request == null ? "2K" : text(request.get("size"), "2K");
            String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
            List<Asset> sheets = new ArrayList<>();
            List<Asset> sprites = new ArrayList<>();
            int batchIndex = 1;

            for (ExpressionBatch batch : splitExpressionBatches(expressions)) {
                String sheetKey = safeKey(character.getCharacterKey()) + "_expression_sheet_" + batchIndex + "_" + timestamp;
                String prompt = buildExpressionSheetPrompt(character, batch);
                byte[] imageBytes = generateImageBytes(prompt, model, size);
                BufferedImage sheetImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
                if (sheetImage == null) {
                    throw new RuntimeException("AI 返回的表情合集不是有效图片");
                }

                Path sheetRelative = Path.of("generated", "expression-sheets", character.getProjectId().toString());
                Path sheetDir = Path.of(uploadDir).resolve(sheetRelative);
                Files.createDirectories(sheetDir);
                String sheetFileName = sheetKey + ".png";
                Files.write(sheetDir.resolve(sheetFileName), imageBytes);

                Asset sheetAsset = assetRepository.findByProjectIdAndAssetKey(character.getProjectId(), sheetKey);
                if (sheetAsset == null) sheetAsset = new Asset();
                sheetAsset.setProjectId(character.getProjectId());
                sheetAsset.setAssetKey(sheetKey);
                sheetAsset.setAssetName(character.getDisplayName() + " 表情合集 " + batchIndex);
                sheetAsset.setAssetType("otherImage");
                sheetAsset.setFilePath("/uploads/" + sheetRelative.toString().replace("\\", "/") + "/" + sheetFileName);
                sheetAsset.setPrompt(prompt);
                sheets.add(assetRepository.save(sheetAsset));

                sprites.addAll(cropExpressionSprites(character, sheetImage, batch, prompt, overwrite));
                batchIndex++;
            }

            return ResponseEntity.ok(Map.of(
                "sheets", sheets,
                "sprites", sprites,
                "message", "表情合集已生成并切分入库"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return ResponseEntity.status(400).body(Map.of("error", "表情合集生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/characters/{id}/split-expression-sheet")
    public ResponseEntity<?> splitExpressionSheet(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> request) {
        try {
            Character character = characterService.findById(id);
            if (character == null) {
                return ResponseEntity.status(404).body(Map.of("error", "角色不存在"));
            }

            Long assetId = request == null ? null : toLong(request.get("assetId"));
            if (assetId == null) {
                return ResponseEntity.status(400).body(Map.of("error", "缺少表情合集 assetId"));
            }

            Asset sheetAsset = assetRepository.findById(assetId).orElse(null);
            if (sheetAsset == null || !character.getProjectId().equals(sheetAsset.getProjectId())) {
                return ResponseEntity.status(404).body(Map.of("error", "表情合集不存在"));
            }
            if (sheetAsset.getFilePath() == null || sheetAsset.getFilePath().isBlank()) {
                return ResponseEntity.status(400).body(Map.of("error", "表情合集没有文件路径"));
            }

            BufferedImage sheetImage = ImageIO.read(resolveUploadFile(sheetAsset.getFilePath()).toFile());
            if (sheetImage == null) {
                return ResponseEntity.status(400).body(Map.of("error", "表情合集不是有效图片"));
            }

            boolean overwrite = request != null && Boolean.TRUE.equals(request.get("overwrite"));
            List<String> expressions = parseSplitExpressions(request);
            int columns = request == null ? 0 : toInt(request.get("columns"));
            int rows = request == null ? 0 : toInt(request.get("rows"));
            if (columns <= 0 || rows <= 0) {
                columns = 3;
                rows = 2;
            }
            ExpressionBatch requestedGrid = new ExpressionBatch(columns, rows, expressions);
            List<Asset> sprites = cropExpressionSprites(character, sheetImage, requestedGrid, safe(sheetAsset.getPrompt()), overwrite);

            return ResponseEntity.ok(Map.of(
                "sprites", sprites,
                "message", "表情合集已切分",
                "count", sprites.size()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(400).body(Map.of("error", "表情合集切分失败: " + e.getMessage()));
        }
    }

    private String buildSpritePrompt(Character character) {
        return String.join(", ",
            "anime style single character sprite for visual novel",
            "transparent PNG character sprite",
            "knee-up or full-body composition",
            "full character visible with some margin",
            "centered character",
            "standing pose",
            "transparent background",
            "PNG with alpha channel",
            "portrait asset for Ren'Py visual novel",
            "designed for 1280x720 game screen",
            "isolated character only",
            "high quality",
            "clean lineart",
            "anime illustration style",
            "character name: " + safe(character.getDisplayName()),
            "gender: " + genderLabel(character.getGender()),
            "appearance: " + safe(character.getAppearance()),
            "personality: " + safe(character.getPersonality()),
            "description: " + safe(character.getDescription()),
            "solo character",
            "no background elements",
            "no cropped head",
            "no cropped feet if full body",
            "no text",
            "no name tag",
            "no watermark",
            "no caption"
        );
    }

    private List<String> parseExpressions(Map<String, Object> request) {
        if (request == null || !(request.get("expressions") instanceof List<?> values)) {
            return defaultExpressions();
        }
        List<String> expressions = values.stream()
            .map(String::valueOf)
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .distinct()
            .toList();
        return expressions.isEmpty() ? defaultExpressions() : expressions;
    }

    private List<String> defaultExpressions() {
        return List.of(
            "微笑", "憋笑", "认真", "无奈", "笑容灿烂", "疑惑", "脸红", "好奇", "得意",
            "若有所思", "惊讶", "尴尬", "愣住", "期待", "害羞", "神秘微笑", "意外"
        );
    }

    private List<ExpressionBatch> splitExpressionBatches(List<String> expressions) {
        List<ExpressionBatch> batches = new ArrayList<>();
        int index = 0;
        while (index < expressions.size()) {
            int remaining = expressions.size() - index;
            int count;
            int columns;
            int rows;
            if (remaining >= 9) {
                count = 9;
                columns = 3;
                rows = 3;
            } else if (remaining <= 4) {
                count = remaining;
                columns = 2;
                rows = 2;
            } else {
                count = remaining;
                columns = 3;
                rows = 3;
            }
            batches.add(new ExpressionBatch(columns, rows, expressions.subList(index, index + count)));
            index += count;
        }
        return batches;
    }

    private String buildExpressionSheetPrompt(Character character, ExpressionBatch batch) {
        List<String> ordered = new ArrayList<>();
        for (int i = 0; i < batch.expressions().size(); i++) {
            String expression = batch.expressions().get(i);
            ordered.add("cell " + (i + 1) + ": " + EXPRESSION_PROMPTS.getOrDefault(expression, expression));
        }
        return String.join(", ",
            "anime visual novel character expression sheet",
            "arranged evenly in " + batch.columns() + " columns and " + batch.rows() + " rows",
            "invisible grid layout for cropping",
            "exactly one character sprite centered in each invisible cell",
            "same single character in every cell",
            "same hairstyle, same outfit, same body proportion, same pose, same art style",
            "transparent PNG background only",
            "alpha transparent background",
            "no scene background, no room, no landscape, no pattern, no checkerboard printed into the image",
            "clean separation between character sprites, no overlap",
            "no extra people, no animals, no pets, no cat, no dog, no mascot, no objects, no props, no accessories except the character's normal outfit",
            "no name, no character name, no title",
            "strictly no text anywhere in the image",
            "strictly no Chinese characters, no Japanese characters, no English letters, no numbers",
            "do not draw expression names",
            "do not draw labels, captions, title boxes, speech bubbles, signs, UI elements, frames, borders, watermarks, logos, or grid lines",
            "expression words are generation instructions only and must not appear visually",
            "knee-up character sprite, full character visible with margin",
            "gender: " + genderLabel(character.getGender()),
            "appearance: " + safe(character.getAppearance()),
            "row-major expression instructions: " + String.join("; ", ordered),
            "unused cells should be empty transparent background",
            "negative prompt: text, letters, Chinese characters, name tag, label, caption, title, logo, watermark, speech bubble, UI, border, frame, grid line, pet, cat, dog, animal, mascot, extra character, prop, object, background scene"
        );
    }

    private List<Asset> cropExpressionSprites(Character character, BufferedImage sheetImage, ExpressionBatch batch, String prompt, boolean overwrite) throws IOException {
        List<Asset> sprites = new ArrayList<>();
        int cellWidth = sheetImage.getWidth() / batch.columns();
        int cellHeight = sheetImage.getHeight() / batch.rows();
        Path relative = Path.of("generated", "expressions", character.getProjectId().toString());
        Path dir = Path.of(uploadDir).resolve(relative);
        Files.createDirectories(dir);

        for (int i = 0; i < batch.expressions().size(); i++) {
            String expression = batch.expressions().get(i);
            if (expression == null || expression.isBlank()) {
                continue;
            }
            String assetKey = safeKey(character.getCharacterKey()) + "_" + expressionKey(expression);
            Asset asset = assetRepository.findByProjectIdAndAssetKey(character.getProjectId(), assetKey);
            if (asset != null && !overwrite && asset.getFilePath() != null && !asset.getFilePath().isBlank()) {
                sprites.add(asset);
                continue;
            }
            if (asset == null) asset = new Asset();

            int col = i % batch.columns();
            int row = i / batch.columns();
            int x = col * cellWidth;
            int y = row * cellHeight;
            int width = col == batch.columns() - 1 ? sheetImage.getWidth() - x : cellWidth;
            int height = row == batch.rows() - 1 ? sheetImage.getHeight() - y : cellHeight;
            BufferedImage sprite = prepareExpressionSprite(sheetImage.getSubimage(x, y, width, height));
            if (!hasSpriteContent(sprite)) {
                continue;
            }

            String fileName = assetKey + ".png";
            ImageIO.write(sprite, "png", dir.resolve(fileName).toFile());

            asset.setProjectId(character.getProjectId());
            asset.setAssetKey(assetKey);
            asset.setAssetName(character.getDisplayName() + "_" + expression);
            asset.setAssetType("characterSprite");
            asset.setFilePath("/uploads/" + relative.toString().replace("\\", "/") + "/" + fileName);
            asset.setPrompt(prompt + ", cropped expression: " + expression);
            sprites.add(assetRepository.save(asset));
        }
        return sprites;
    }

    private List<String> parseSplitExpressions(Map<String, Object> request) {
        if (request == null || !(request.get("expressions") instanceof List<?> values)) {
            return defaultExpressions();
        }
        List<String> expressions = values.stream()
            .map(value -> value == null ? "" : String.valueOf(value).trim())
            .toList();
        return expressions.isEmpty() ? defaultExpressions() : expressions;
    }

    private ExpressionBatch batchWithRequestedGrid(ExpressionBatch batch, Map<String, Object> request, BufferedImage sheetImage) {
        int columns = request == null ? 0 : toInt(request.get("columns"));
        int rows = request == null ? 0 : toInt(request.get("rows"));
        if (columns <= 0 || rows <= 0) {
            columns = batch.columns();
            rows = batch.rows();
            if (sheetImage.getWidth() > sheetImage.getHeight() * 1.2 && batch.expressions().size() <= 6) {
                columns = 3;
                rows = 2;
            }
        }
        return new ExpressionBatch(columns, rows, batch.expressions());
    }

    private int expressionSheetIndex(Asset asset) {
        String key = asset.getAssetKey() == null ? "" : asset.getAssetKey();
        Matcher matcher = EXPRESSION_SHEET_INDEX_PATTERN.matcher(key);
        if (matcher.find()) {
            return Math.max(1, Integer.parseInt(matcher.group(1)));
        }
        return 1;
    }

    private Path resolveUploadFile(String filePath) {
        String decoded = URLDecoder.decode(filePath, StandardCharsets.UTF_8).replace("\\", "/");
        if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
            throw new RuntimeException("不支持切分远程图片，请先保存到本地 uploads 目录");
        }
        if (decoded.startsWith("/uploads/")) {
            decoded = decoded.substring("/uploads/".length());
        } else if (decoded.startsWith("uploads/")) {
            decoded = decoded.substring("uploads/".length());
        }

        Path uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
        Path resolved = uploadRoot.resolve(decoded).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new RuntimeException("表情合集路径不在 uploads 目录内");
        }
        if (!Files.exists(resolved)) {
            throw new RuntimeException("表情合集文件不存在: " + filePath);
        }
        return resolved;
    }

    private byte[] generateImageBytes(String prompt, String model, String size) throws IOException, InterruptedException {
        ensureApiKey();
        String imageUrl = requestDashScopeImageUrl(prompt, model, size);
        return downloadFile(imageUrl);
    }

    private BufferedImage prepareExpressionSprite(BufferedImage source) {
        if (hasEnoughTransparentBackground(source)) {
            return copyAsArgb(source);
        }

        BufferedImage checkerRemoved = removeCheckerboardBackground(source);
        if (checkerRemoved != null) {
            return checkerRemoved;
        }

        return removeSpriteBackground(source);
    }

    private boolean hasEnoughTransparentBackground(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int transparent = 0;
        int total = width * height;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int alpha = (source.getRGB(x, y) >>> 24) & 0xff;
                if (alpha < 16) {
                    transparent++;
                }
            }
        }
        return transparent / (double) total > 0.08;
    }

    private boolean hasSpriteContent(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int visible = 0;
        int total = width * height;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int alpha = (source.getRGB(x, y) >>> 24) & 0xff;
                if (alpha >= 16) {
                    visible++;
                }
            }
        }
        return visible / (double) total > 0.02;
    }

    private BufferedImage copyAsArgb(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                output.setRGB(x, y, source.getRGB(x, y));
            }
        }
        return output;
    }

    private BufferedImage removeCheckerboardBackground(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width < 16 || height < 16) {
            return null;
        }

        BufferedImage output = copyAsArgb(source);
        boolean[] visited = new boolean[width * height];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        for (int x = 0; x < width; x++) {
            enqueueCheckerPixel(source, visited, queue, x, 0);
            enqueueCheckerPixel(source, visited, queue, x, height - 1);
        }
        for (int y = 0; y < height; y++) {
            enqueueCheckerPixel(source, visited, queue, 0, y);
            enqueueCheckerPixel(source, visited, queue, width - 1, y);
        }

        int transparentCount = 0;
        int[] dx = { -1, 0, 1, -1, 1, -1, 0, 1 };
        int[] dy = { -1, -1, -1, 0, 0, 1, 1, 1 };
        while (!queue.isEmpty()) {
            int index = queue.removeFirst();
            int x = index % width;
            int y = index / width;
            output.setRGB(x, y, 0x00000000);
            transparentCount++;

            for (int i = 0; i < dx.length; i++) {
                int nx = x + dx[i];
                int ny = y + dy[i];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    enqueueCheckerPixel(source, visited, queue, nx, ny);
                }
            }
        }

        double transparentRatio = transparentCount / (double) (width * height);
        return transparentRatio > 0.08 ? output : null;
    }

    private void enqueueCheckerPixel(BufferedImage source, boolean[] visited, ArrayDeque<Integer> queue, int x, int y) {
        int width = source.getWidth();
        int index = y * width + x;
        if (visited[index]) {
            return;
        }
        visited[index] = true;
        if (looksLikeCheckerColor(new Color(source.getRGB(x, y), true))) {
            queue.addLast(index);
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

    private BufferedImage removeSpriteBackground(BufferedImage source) {
        BufferedImage output = copyAsArgb(source);
        int width = output.getWidth();
        int height = output.getHeight();

        List<Integer> backgroundColors = estimateEdgeBackgroundColors(output);
        boolean[] visited = new boolean[width * height];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        for (int x = 0; x < width; x++) {
            enqueueBackgroundPixel(output, visited, queue, x, 0, backgroundColors);
            enqueueBackgroundPixel(output, visited, queue, x, height - 1, backgroundColors);
        }
        for (int y = 0; y < height; y++) {
            enqueueBackgroundPixel(output, visited, queue, 0, y, backgroundColors);
            enqueueBackgroundPixel(output, visited, queue, width - 1, y, backgroundColors);
        }

        int[] dx = { 1, -1, 0, 0 };
        int[] dy = { 0, 0, 1, -1 };
        while (!queue.isEmpty()) {
            int index = queue.removeFirst();
            int x = index % width;
            int y = index / width;
            output.setRGB(x, y, output.getRGB(x, y) & 0x00ffffff);

            for (int i = 0; i < dx.length; i++) {
                int nx = x + dx[i];
                int ny = y + dy[i];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    enqueueBackgroundPixel(output, visited, queue, nx, ny, backgroundColors);
                }
            }
        }

        return output;
    }

    private void enqueueBackgroundPixel(BufferedImage image, boolean[] visited, ArrayDeque<Integer> queue, int x, int y, List<Integer> backgroundColors) {
        int width = image.getWidth();
        int index = y * width + x;
        if (visited[index]) {
            return;
        }
        visited[index] = true;
        if (isBackgroundPixel(image.getRGB(x, y), backgroundColors)) {
            queue.addLast(index);
        }
    }

    private List<Integer> estimateEdgeBackgroundColors(BufferedImage image) {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        int width = image.getWidth();
        int height = image.getHeight();
        for (int x = 0; x < width; x += 4) {
            countQuantizedColor(counts, image.getRGB(x, 0));
            countQuantizedColor(counts, image.getRGB(x, height - 1));
        }
        for (int y = 0; y < height; y += 4) {
            countQuantizedColor(counts, image.getRGB(0, y));
            countQuantizedColor(counts, image.getRGB(width - 1, y));
        }

        return counts.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(6)
            .map(Map.Entry::getKey)
            .toList();
    }

    private void countQuantizedColor(Map<Integer, Integer> counts, int argb) {
        int alpha = (argb >>> 24) & 0xff;
        if (alpha < 16) {
            return;
        }
        int r = ((argb >>> 16) & 0xff) & 0xf0;
        int g = ((argb >>> 8) & 0xff) & 0xf0;
        int b = (argb & 0xff) & 0xf0;
        int key = (0xff << 24) | (r << 16) | (g << 8) | b;
        counts.merge(key, 1, Integer::sum);
    }

    private boolean isBackgroundPixel(int argb, List<Integer> backgroundColors) {
        int alpha = (argb >>> 24) & 0xff;
        if (alpha < 16) {
            return true;
        }
        int r = (argb >>> 16) & 0xff;
        int g = (argb >>> 8) & 0xff;
        int b = argb & 0xff;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int avg = (r + g + b) / 3;

        if (max - min <= 18 && avg >= 135) {
            return true;
        }

        for (int background : backgroundColors) {
            if (colorDistanceSquared(argb, background) <= 2400) {
                return true;
            }
        }
        return false;
    }

    private int colorDistanceSquared(int first, int second) {
        int dr = ((first >>> 16) & 0xff) - ((second >>> 16) & 0xff);
        int dg = ((first >>> 8) & 0xff) - ((second >>> 8) & 0xff);
        int db = (first & 0xff) - (second & 0xff);
        return dr * dr + dg * dg + db * db;
    }

    private String requestDashScopeImageUrl(String prompt, String model, String size) throws IOException, InterruptedException {
        JsonNode response = postJson(
            DASHSCOPE_API_BASE + "/services/aigc/multimodal-generation/generation",
            buildWan27Payload(prompt, model, size),
            false
        );
        String imageUrl = firstImageUrl(response);
        if (imageUrl != null) {
            return imageUrl;
        }
        String taskId = firstText(response, "task_id");
        if (taskId != null) {
            return pollTaskImageUrl(taskId);
        }
        throw new RuntimeException("DashScope 未返回图片 URL: " + response);
    }

    private Map<String, Object> buildWan27Payload(String prompt, String model, String size) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model == null || model.isBlank() ? "wan2.7-image" : model);
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("messages", List.of(Map.of(
            "role", "user",
            "content", List.of(Map.of("text", prompt))
        )));
        payload.put("input", input);
        payload.put("parameters", Map.of(
            "size", normalizeWan27Size(size),
            "n", 1,
            "watermark", false,
            "thinking_mode", true
        ));
        return payload;
    }

    private JsonNode postJson(String url, Map<String, Object> payload, boolean async) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Authorization", "Bearer " + dashScopeApiKey)
            .header("Content-Type", "application/json");
        if (async) {
            builder.header("X-DashScope-Async", "enable");
        }
        HttpRequest request = builder.POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload))).build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode body = objectMapper.readTree(response.body());
        if (response.statusCode() >= 300 || body.hasNonNull("code")) {
            throw new RuntimeException("DashScope 调用失败: " + errorMessage(body, response.body()));
        }
        return body;
    }

    private String pollTaskImageUrl(String taskId) throws IOException, InterruptedException {
        for (int i = 0; i < MAX_POLL_ATTEMPTS; i++) {
            Thread.sleep(3000);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DASHSCOPE_API_BASE + "/tasks/" + taskId))
                .header("Authorization", "Bearer " + dashScopeApiKey)
                .GET()
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode body = objectMapper.readTree(response.body());
            if (response.statusCode() >= 300 || body.hasNonNull("code")) {
                throw new RuntimeException("DashScope 查询失败: " + errorMessage(body, response.body()));
            }
            String status = firstText(body, "task_status");
            if ("SUCCEEDED".equals(status)) {
                String imageUrl = firstImageUrl(body);
                if (imageUrl != null) {
                    return imageUrl;
                }
                throw new RuntimeException("DashScope 任务成功但未返回图片 URL: " + body);
            }
            if ("FAILED".equals(status) || "UNKNOWN".equals(status) || "CANCELED".equals(status)) {
                throw new RuntimeException("DashScope 任务失败: " + errorMessage(body, body.toString()));
            }
        }
        throw new RuntimeException("DashScope 图片生成超时，请稍后重试");
    }

    private byte[] downloadFile(String fileUrl) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(fileUrl)).GET().build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() >= 300) {
            throw new RuntimeException("下载生成图片失败，HTTP " + response.statusCode());
        }
        return response.body();
    }

    private String firstImageUrl(JsonNode node) {
        if (node == null) return null;
        JsonNode image = node.findValue("image");
        if (image != null && image.isTextual() && !image.asText().isBlank()) {
            return image.asText();
        }
        JsonNode url = node.findValue("url");
        if (url != null && url.isTextual() && looksLikeImageUrl(url.asText())) {
            return url.asText();
        }
        return null;
    }

    private String firstText(JsonNode node, String name) {
        if (node == null) return null;
        JsonNode value = node.findValue(name);
        return value != null && value.isTextual() && !value.asText().isBlank() ? value.asText() : null;
    }

    private String errorMessage(JsonNode body, String fallback) {
        String message = firstText(body, "message");
        String code = firstText(body, "code");
        if (message == null || message.isBlank()) {
            return fallback;
        }
        return code == null || code.isBlank() ? message : code + " - " + message;
    }

    private String normalizeWan27Size(String size) {
        if ("1K".equalsIgnoreCase(size) || "2K".equalsIgnoreCase(size) || "4K".equalsIgnoreCase(size)) {
            return size.toUpperCase();
        }
        return "2K";
    }

    private boolean looksLikeImageUrl(String value) {
        String decoded = URLDecoder.decode(value, StandardCharsets.UTF_8).toLowerCase();
        int query = decoded.indexOf('?');
        if (query >= 0) {
            decoded = decoded.substring(0, query);
        }
        return decoded.endsWith(".png") || decoded.endsWith(".jpg") || decoded.endsWith(".jpeg") || decoded.endsWith(".webp");
    }

    private void ensureApiKey() {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            throw new RuntimeException("请先配置 DASHSCOPE_API_KEY 或 dashscope.api-key");
        }
    }

    private String expressionKey(String expression) {
        return EXPRESSION_KEYS.getOrDefault(expression, safeKey(expression));
    }

    private String text(Object value, String fallback) {
        if (value == null) return fallback;
        String text = String.valueOf(value).trim();
        return text.isBlank() ? fallback : text;
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        try {
            String text = String.valueOf(value).trim();
            return text.isBlank() ? null : Long.parseLong(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number number) return number.intValue();
        try {
            String text = String.valueOf(value).trim();
            return text.isBlank() ? 0 : Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String safeKey(String value) {
        String key = value == null ? "" : value.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        return key.isBlank() ? "asset" : key;
    }

    private String genderLabel(String gender) {
        if ("male".equals(gender)) return "male";
        if ("female".equals(gender)) return "female";
        if ("other".equals(gender)) return "androgynous or custom gender";
        return "unspecified";
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "not specified" : value;
    }

    private record ExpressionBatch(int columns, int rows, List<String> expressions) {}
}
