package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.service.CharacterService;
import cn.edu.cuc.airenpy.service.CharacterSpriteService;
import cn.edu.cuc.airenpy.support.DashScopeImageClient;
import cn.edu.cuc.airenpy.support.ImageBackgroundRemover;
import cn.edu.cuc.airenpy.support.ResourceNotFoundException;
import cn.edu.cuc.airenpy.support.UploadStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CharacterSpriteServiceImpl implements CharacterSpriteService {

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
    private AssetRepository assetRepository;

    @Autowired
    private DashScopeImageClient dashScopeImageClient;

    @Autowired
    private ImageBackgroundRemover backgroundRemover;

    @Autowired
    private UploadStorage uploadStorage;

    @Override
    public Map<String, Object> generateSprite(Long characterId, Map<String, Object> request)
            throws IOException, InterruptedException {
        Character character = characterService.findById(characterId);
        if (character == null) {
            throw new ResourceNotFoundException("角色不存在");
        }

        String model = request == null ? "wan2.7-image" : text(request.get("model"), "wan2.7-image");
        String size = request == null ? "2K" : text(request.get("size"), "2K");
        String prompt = buildSpritePrompt(character);

        // 1. 调用文生图生成立绘
        byte[] imageBytes = dashScopeImageClient.generateImageBytes(prompt, model, size, false);
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (source == null) {
            throw new RuntimeException("AI 返回的立绘不是有效图片");
        }
        // 2. 去背景, 得到透明立绘
        BufferedImage sprite = backgroundRemover.removeBackground(source);

        // 3. 落盘到 uploads/generated/sprites/<projectId>/
        String assetKey = safeKey(character.getCharacterKey()) + "_normal";
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        Path dir = uploadStorage.createDir("generated", "sprites", character.getProjectId().toString());
        Path file = dir.resolve(assetKey + "_" + timestamp + ".png");
        ImageIO.write(sprite, "png", file.toFile());
        String filePath = uploadStorage.publicUrl(file);

        // 4. 写入/更新资源记录
        Asset asset = assetRepository.findByProjectIdAndAssetKey(character.getProjectId(), assetKey);
        if (asset == null) {
            asset = new Asset();
            asset.setProjectId(character.getProjectId());
            asset.setAssetKey(assetKey);
            asset.setAssetType("characterSprite");
        }
        asset.setAssetName(character.getDisplayName() + " 默认立绘");
        asset.setPrompt(prompt);
        asset.setFilePath(filePath);
        Asset saved = assetRepository.save(asset);

        return Map.of(
            "imageUrl", saved.getFilePath(),
            "asset", saved,
            "message", "立绘生成成功"
        );
    }

    @Override
    @Transactional
    public Map<String, Object> generateExpressionSheet(Long characterId, Map<String, Object> request)
            throws IOException, InterruptedException {
        Character character = characterService.findById(characterId);
        if (character == null) {
            throw new ResourceNotFoundException("角色不存在");
        }

        List<String> expressions = parseSplitExpressions(request);
        if (expressions.isEmpty()) {
            throw new RuntimeException("请至少提供一个表情");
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
            byte[] imageBytes = dashScopeImageClient.generateImageBytes(prompt, model, size, false);
            BufferedImage sheetImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (sheetImage == null) {
                throw new RuntimeException("AI 返回的表情合集不是有效图片");
            }

            String sheetUrl = uploadStorage.storeBytes(
                imageBytes, sheetKey + ".png",
                "generated", "expression-sheets", character.getProjectId().toString());

            Asset sheetAsset = assetRepository.findByProjectIdAndAssetKey(character.getProjectId(), sheetKey);
            if (sheetAsset == null) sheetAsset = new Asset();
            sheetAsset.setProjectId(character.getProjectId());
            sheetAsset.setAssetKey(sheetKey);
            sheetAsset.setAssetName(character.getDisplayName() + " 表情合集 " + batchIndex);
            sheetAsset.setAssetType("otherImage");
            sheetAsset.setFilePath(sheetUrl);
            sheetAsset.setPrompt(prompt);
            sheets.add(assetRepository.save(sheetAsset));

            sprites.addAll(cropExpressionSprites(character, sheetImage, batch, prompt, overwrite));
            batchIndex++;
        }

        return Map.of(
            "sheets", sheets,
            "sprites", sprites,
            "message", "表情合集已生成并切分入库"
        );
    }

    @Override
    @Transactional
    public Map<String, Object> splitExpressionSheet(Long characterId, Map<String, Object> request)
            throws IOException {
        Character character = characterService.findById(characterId);
        if (character == null) {
            throw new ResourceNotFoundException("角色不存在");
        }

        Long assetId = request == null ? null : toLong(request.get("assetId"));
        if (assetId == null) {
            throw new RuntimeException("缺少表情合集 assetId");
        }

        Asset sheetAsset = assetRepository.findById(assetId).orElse(null);
        if (sheetAsset == null || !character.getProjectId().equals(sheetAsset.getProjectId())) {
            throw new ResourceNotFoundException("表情合集不存在");
        }
        if (sheetAsset.getFilePath() == null || sheetAsset.getFilePath().isBlank()) {
            throw new RuntimeException("表情合集没有文件路径");
        }

        BufferedImage sheetImage = ImageIO.read(uploadStorage.resolveExisting(sheetAsset.getFilePath()).toFile());
        if (sheetImage == null) {
            throw new RuntimeException("表情合集不是有效图片");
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

        return Map.of(
            "sprites", sprites,
            "message", "表情合集已切分",
            "count", sprites.size()
        );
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
        Path dir = uploadStorage.createDir("generated", "expressions", character.getProjectId().toString());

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
            BufferedImage sprite = backgroundRemover.removeBackground(sheetImage.getSubimage(x, y, width, height));
            if (!backgroundRemover.hasContent(sprite)) {
                continue;
            }

            Path file = dir.resolve(assetKey + ".png");
            ImageIO.write(sprite, "png", file.toFile());

            asset.setProjectId(character.getProjectId());
            asset.setAssetKey(assetKey);
            asset.setAssetName(character.getDisplayName() + "_" + expression);
            asset.setAssetType("characterSprite");
            asset.setFilePath(uploadStorage.publicUrl(file));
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
