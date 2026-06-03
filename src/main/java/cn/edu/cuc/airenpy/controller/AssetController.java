package cn.edu.cuc.airenpy.controller;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.repository.ProjectRepository;
import cn.edu.cuc.airenpy.repository.UserRepository;
import cn.edu.cuc.airenpy.service.AssetService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class AssetController {

    private static final String DASHSCOPE_API_BASE = "https://dashscope.aliyuncs.com/api/v1";
    private static final int MAX_POLL_ATTEMPTS = 30;

    @Autowired
    private AssetService assetService;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${dashscope.api-key:${DASHSCOPE_API_KEY:}}")
    private String dashScopeApiKey;

    @Value("${music.provider:minimax}")
    private String musicProvider;

    @Value("${music.minimax.api-key:${MINIMAX_API_KEY:}}")
    private String minimaxApiKey;

    @Value("${music.minimax.base-url:https://api.minimaxi.com/v1}")
    private String minimaxBaseUrl;

    @Value("${music.minimax.model:music-2.6-free}")
    private String minimaxModel;

    @Value("${music.minimax.sample-rate:44100}")
    private int minimaxSampleRate;

    @Value("${music.minimax.bitrate:256000}")
    private int minimaxBitrate;

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @GetMapping("/assets/project/{projectId}")
    public ResponseEntity<?> getAssets(@PathVariable Long projectId) {
        List<Asset> assets = assetService.findByProjectId(projectId);
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/assets/gallery")
    public ResponseEntity<?> getGallery(@RequestParam(defaultValue = "12") int limit) {
        List<Asset> assets = findAdminGalleryAssets();
        if (assets.size() > limit) {
            assets = assets.subList(0, limit);
        }
        return ResponseEntity.ok(assets);
    }

    private List<Asset> findAdminGalleryAssets() {
        Set<String> galleryProjectNames = Set.of("pro1", "pro2");
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null || admin.getId() == null) {
            return imageGalleryAssets(assetService.findAll());
        }
        List<Long> projectIds = projectRepository.findByOwnerId(admin.getId()).stream()
            .filter(project -> project.getName() != null && galleryProjectNames.contains(project.getName().trim().toLowerCase()))
            .map(Project::getId)
            .toList();
        if (projectIds.isEmpty()) {
            return imageGalleryAssets(assetService.findAll());
        }
        List<Asset> assets = new ArrayList<>();
        for (Long projectId : projectIds) {
            assets.addAll(assetRepository.findByProjectId(projectId));
        }
        return imageGalleryAssets(assets);
    }

    private List<Asset> imageGalleryAssets(List<Asset> assets) {
        return assets.stream()
            .filter(asset -> asset.getFilePath() != null && !asset.getFilePath().isBlank())
            .filter(asset -> "background".equals(asset.getAssetType()) || "characterSprite".equals(asset.getAssetType()) || "otherImage".equals(asset.getAssetType()))
            .sorted(
                Comparator.comparingInt(this::galleryTypePriority)
                    .thenComparing(Asset::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            )
            .toList();
    }

    private int galleryTypePriority(Asset asset) {
        return "background".equals(asset.getAssetType()) ? 0 : 1;
    }

    @PostMapping("/assets")
    public ResponseEntity<?> createAsset(@RequestBody Asset asset) {
        Asset saved = assetService.create(asset.getProjectId(), asset);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/assets/{id}")
    public ResponseEntity<?> updateAsset(@PathVariable Long id, @RequestBody Asset asset) {
        asset.setId(id);
        Asset saved = assetService.create(asset.getProjectId(), asset);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/assets/{id}")
    public ResponseEntity<?> deleteAsset(@PathVariable Long id) {
        assetService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PostMapping("/assets/{id}/remove-background")
    public ResponseEntity<?> removeAssetBackground(@PathVariable Long id) {
        try {
            Asset asset = assetRepository.findById(id).orElse(null);
            if (asset == null) {
                return ResponseEntity.status(404).body(Map.of("error", "资源不存在"));
            }
            if (!"characterSprite".equals(asset.getAssetType()) && !"otherImage".equals(asset.getAssetType())) {
                return ResponseEntity.status(400).body(Map.of("error", "仅支持图片资源抠图"));
            }
            if (asset.getFilePath() == null || asset.getFilePath().isBlank()) {
                return ResponseEntity.status(400).body(Map.of("error", "资源没有文件路径"));
            }

            Path imagePath = resolveUploadFile(asset.getFilePath());
            BufferedImage source = ImageIO.read(imagePath.toFile());
            if (source == null) {
                return ResponseEntity.status(400).body(Map.of("error", "资源不是有效图片"));
            }

            BufferedImage output = hasEnoughTransparentBackground(source)
                ? copyAsArgb(source)
                : removeCheckerboardBackground(source);
            if (output == null) {
                output = removeSpriteBackground(source);
            }
            ImageIO.write(output, "png", imagePath.toFile());
            return ResponseEntity.ok(assetRepository.save(asset));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(400).body(Map.of("error", "抠图失败: " + e.getMessage()));
        }
    }

    @PostMapping("/assets/ai-generate")
    public ResponseEntity<?> aiGenerateBackground(@RequestBody Map<String, Object> request) {
        try {
            Long projectId = toLong(request.get("projectId"));
            if (projectId == null) {
                return ResponseEntity.status(400).body(Map.of("error", "缺少 projectId"));
            }

            String prompt = text(request.get("prompt"), "");
            String assetKey = safeKey(text(request.get("assetKey"), "generated_cover"));
            String assetName = text(request.get("assetName"), "AI 生成封面图");
            String model = text(request.get("model"), "wan2.7-image");
            String size = text(request.get("size"), "2K");
            boolean enableSequential = Boolean.TRUE.equals(request.get("enableSequential"));
            String renpyPrompt = buildBackgroundPrompt(prompt);

            String filePath = generateImageToUpload(projectId, assetKey, renpyPrompt, model, size, enableSequential);
            Asset asset = assetRepository.findByProjectIdAndAssetKey(projectId, assetKey);
            if (asset == null) {
                asset = new Asset();
            }
            asset.setProjectId(projectId);
            asset.setAssetKey(assetKey);
            asset.setAssetName(assetName);
            asset.setAssetType("background");
            asset.setFilePath(filePath);
            asset.setPrompt(renpyPrompt);
            return ResponseEntity.ok(assetRepository.save(asset));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/assets/ai-generate-music")
    public ResponseEntity<?> aiGenerateMusic(@RequestBody Map<String, Object> request) {
        try {
            Long projectId = toLong(request.get("projectId"));
            if (projectId == null) {
                return ResponseEntity.status(400).body(Map.of("error", "缺少 projectId"));
            }

            String prompt = text(request.get("prompt"), "");
            String lyrics = text(request.get("lyrics"), "");
            if (prompt.isBlank() && lyrics.isBlank()) {
                return ResponseEntity.status(400).body(Map.of("error", "prompt 和 lyrics 至少填写一个"));
            }

            String assetKey = safeKey(text(request.get("assetKey"), "generated_music"));
            String assetName = text(request.get("assetName"), "AI 生成音乐");
            String model = normalizeMusicModel(text(request.get("model"), defaultMusicModel()));
            String gender = normalizeGender(text(request.get("gender"), "female"));
            String format = normalizeAudioFormat(text(request.get("format"), "mp3"));

            String filePath = generateMusicToUpload(projectId, assetKey, prompt, lyrics, model, gender, format);
            Asset asset = assetRepository.findByProjectIdAndAssetKey(projectId, assetKey);
            if (asset == null) {
                asset = new Asset();
            }
            asset.setProjectId(projectId);
            asset.setAssetKey(assetKey);
            asset.setAssetName(assetName);
            asset.setAssetType("audio");
            asset.setFilePath(filePath);
            asset.setPrompt(lyrics.isBlank() ? prompt : lyrics);
            return ResponseEntity.ok(assetRepository.save(asset));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    private String buildBackgroundPrompt(String prompt) {
        return String.join(", ",
            "visual novel background",
            "Ren'Py background asset",
            "16:9 wide composition",
            "1920x1080 resolution",
            "landscape orientation",
            "no characters",
            "no text",
            "no watermark",
            "high quality anime background",
            prompt == null || prompt.isBlank() ? "scene description not specified" : prompt
        );
    }

    private String generateImageToUpload(Long projectId, String assetKey, String prompt, String model, String size, boolean enableSequential) {
        ensureApiKey();
        try {
            String imageUrl = requestDashScopeImageUrl(prompt, model, size, enableSequential);
            byte[] image = downloadImage(imageUrl);

            Path relative = Path.of("generated", "images", projectId.toString());
            Path dir = Path.of(uploadDir).resolve(relative);
            Files.createDirectories(dir);
            String fileName = safeKey(assetKey) + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + ".png";
            Files.write(dir.resolve(fileName), image);
            return "/uploads/" + relative.toString().replace("\\", "/") + "/" + fileName;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("AI 图片生成被中断", e);
        } catch (IOException e) {
            throw new RuntimeException("AI 图片生成失败: " + e.getMessage(), e);
        }
    }

    private String generateMusicToUpload(Long projectId, String assetKey, String prompt, String lyrics, String model, String gender, String format) {
        ensureApiKey();
        try {
            byte[] audio = requestMusicBytes(prompt, lyrics, model, gender, format);

            Path relative = Path.of("generated", "music", projectId.toString());
            Path dir = Path.of(uploadDir).resolve(relative);
            Files.createDirectories(dir);
            String fileName = safeKey(assetKey) + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + "." + format;
            Files.write(dir.resolve(fileName), audio);
            return "/uploads/" + relative.toString().replace("\\", "/") + "/" + fileName;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("AI 音乐生成被中断", e);
        } catch (IOException e) {
            throw new RuntimeException("AI 音乐生成失败: " + e.getMessage(), e);
        }
    }

    private String defaultMusicModel() {
        return "minimax".equalsIgnoreCase(musicProvider) ? minimaxModel : "fun-music-v1";
    }

    private String normalizeMusicModel(String model) {
        if ("minimax".equalsIgnoreCase(musicProvider)) {
            return model != null && model.startsWith("music-") ? model : minimaxModel;
        }
        return model == null || model.isBlank() ? "fun-music-v1" : model;
    }

    private byte[] requestMusicBytes(String prompt, String lyrics, String model, String gender, String format) throws IOException, InterruptedException {
        if ("minimax".equalsIgnoreCase(musicProvider)) {
            return requestMiniMaxMusicBytes(prompt, lyrics, model, format);
        }
        String audioUrl = requestDashScopeMusicUrl(prompt, lyrics, model, gender, format);
        return downloadFile(audioUrl);
    }

    private byte[] requestMiniMaxMusicBytes(String prompt, String lyrics, String model, String format) throws IOException, InterruptedException {
        ensureMiniMaxApiKey();
        JsonNode response = postMiniMaxJson(
            normalizeBaseUrl(minimaxBaseUrl) + "/music_generation",
            buildMiniMaxMusicPayload(prompt, lyrics, model, format)
        );
        JsonNode baseResp = response.findValue("base_resp");
        if (baseResp != null && baseResp.has("status_code") && baseResp.get("status_code").asInt() != 0) {
            throw new RuntimeException("MiniMax 调用失败: " + errorMessage(baseResp, response.toString()));
        }
        String audioUrl = firstHttpAudioUrl(response);
        if (audioUrl != null) {
            return downloadFile(audioUrl);
        }
        String hexAudio = firstMiniMaxAudioHex(response);
        if (hexAudio != null) {
            return hexToBytes(hexAudio);
        }
        throw new RuntimeException("MiniMax 未返回音频数据: " + response);
    }

    private Map<String, Object> buildMiniMaxMusicPayload(String prompt, String lyrics, String model, String format) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model == null || model.isBlank() ? minimaxModel : model);
        payload.put("prompt", prompt);
        if (lyrics != null && !lyrics.isBlank()) {
            payload.put("lyrics", lyrics);
        }
        payload.put("is_instrumental", lyrics == null || lyrics.isBlank());
        payload.put("output_format", "url");
        payload.put("audio_setting", Map.of(
            "sample_rate", minimaxSampleRate,
            "bitrate", minimaxBitrate,
            "format", format
        ));
        return payload;
    }

    private String requestDashScopeMusicUrl(String prompt, String lyrics, String model, String gender, String format) throws IOException, InterruptedException {
        ensureDashScopeApiKey();
        JsonNode response = postJson(
            DASHSCOPE_API_BASE + "/services/audio/music/generation",
            buildMusicPayload(prompt, lyrics, model, gender, format),
            false
        );
        String audioUrl = firstAudioUrl(response);
        if (audioUrl == null) {
            throw new RuntimeException("DashScope 未返回音频 URL: " + response);
        }
        return audioUrl;
    }

    private JsonNode postMiniMaxJson(String url, Map<String, Object> payload) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Authorization", "Bearer " + minimaxApiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
            .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode body = objectMapper.readTree(response.body());
        if (response.statusCode() >= 300) {
            throw new RuntimeException("MiniMax 调用失败: " + errorMessage(body, response.body()));
        }
        return body;
    }

    private Map<String, Object> buildMusicPayload(String prompt, String lyrics, String model, String gender, String format) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model == null || model.isBlank() ? "fun-music-v1" : model);

        Map<String, Object> input = new LinkedHashMap<>();
        if (lyrics != null && !lyrics.isBlank()) {
            input.put("lyrics", lyrics);
        } else {
            input.put("prompt", prompt);
        }
        input.put("gender", gender);
        input.put("format", format);
        payload.put("input", input);
        return payload;
    }

    private String requestDashScopeImageUrl(String prompt, String model, String size, boolean enableSequential) throws IOException, InterruptedException {
        if (model != null && model.startsWith("wan2.7")) {
            JsonNode response = postJson(
                DASHSCOPE_API_BASE + "/services/aigc/multimodal-generation/generation",
                buildWan27Payload(prompt, model, size, enableSequential),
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

        JsonNode response = postJson(
            DASHSCOPE_API_BASE + "/services/aigc/text2image/image-synthesis",
            buildLegacyPayload(prompt, model, size),
            true
        );
        String imageUrl = firstImageUrl(response);
        if (imageUrl != null) {
            return imageUrl;
        }
        String taskId = firstText(response, "task_id");
        if (taskId == null) {
            throw new RuntimeException("DashScope 未返回任务 ID: " + response);
        }
        return pollTaskImageUrl(taskId);
    }

    private Map<String, Object> buildWan27Payload(String prompt, String model, String size, boolean enableSequential) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model == null || model.isBlank() ? "wan2.7-image" : model);

        Map<String, Object> input = new LinkedHashMap<>();
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", "user");
        message.put("content", List.of(Map.of("text", prompt)));
        messages.add(message);
        input.put("messages", messages);
        payload.put("input", input);

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("size", normalizeWan27Size(size));
        parameters.put("n", 1);
        parameters.put("watermark", false);
        parameters.put("thinking_mode", true);
        if (enableSequential) {
            parameters.put("enable_sequential", true);
        }
        payload.put("parameters", parameters);
        return payload;
    }

    private Map<String, Object> buildLegacyPayload(String prompt, String model, String size) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model == null || model.isBlank() ? "wanx2.1-t2i-turbo" : model);
        payload.put("input", Map.of("prompt", prompt));
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("size", normalizeImageSize(size));
        parameters.put("n", 1);
        parameters.put("prompt_extend", true);
        parameters.put("watermark", false);
        parameters.put("negative_prompt", "text, watermark, logo, characters, cropped composition");
        payload.put("parameters", parameters);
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

    private byte[] downloadImage(String imageUrl) throws IOException, InterruptedException {
        return downloadFile(imageUrl);
    }

    private byte[] downloadFile(String fileUrl) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(fileUrl))
            .GET()
            .build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() >= 300) {
            throw new RuntimeException("下载生成文件失败，HTTP " + response.statusCode());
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

    private String firstAudioUrl(JsonNode node) {
        if (node == null) return null;
        String audioUrl = firstText(node, "audio_url");
        if (audioUrl != null) return audioUrl;
        audioUrl = firstText(node, "music_url");
        if (audioUrl != null) return audioUrl;
        audioUrl = firstText(node, "file_url");
        if (audioUrl != null) return audioUrl;
        JsonNode audio = node.findValue("audio");
        if (audio != null && audio.isTextual() && !audio.asText().isBlank()) {
            return audio.asText();
        }
        if (audio != null) {
            JsonNode url = audio.findValue("url");
            if (url != null && url.isTextual() && !url.asText().isBlank()) {
                return url.asText();
            }
        }
        JsonNode url = node.findValue("url");
        if (url != null && url.isTextual() && looksLikeAudioUrl(url.asText())) {
            return url.asText();
        }
        return null;
    }

    private String firstHttpAudioUrl(JsonNode node) {
        String audioUrl = firstAudioUrl(node);
        return audioUrl != null && audioUrl.startsWith("http") ? audioUrl : null;
    }

    private String firstMiniMaxAudioHex(JsonNode node) {
        JsonNode audio = node == null ? null : node.findValue("audio");
        if (audio != null && audio.isTextual()) {
            String value = audio.asText();
            if (!value.startsWith("http") && value.matches("(?i)[0-9a-f]+")) {
                return value;
            }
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
        if (message == null || message.isBlank()) {
            message = firstText(body, "status_msg");
        }
        String code = firstText(body, "code");
        if (code == null || code.isBlank()) {
            JsonNode statusCode = body == null ? null : body.findValue("status_code");
            if (statusCode != null && !statusCode.isNull()) {
                code = statusCode.asText();
            }
        }
        if (message == null || message.isBlank()) {
            return fallback;
        }
        return code == null || code.isBlank() ? message : code + " - " + message;
    }

    private String normalizeImageSize(String size) {
        if ("1K".equalsIgnoreCase(size)) {
            return "1280*720";
        }
        if ("2K".equalsIgnoreCase(size)) {
            return "1920*1080";
        }
        if (size != null && size.matches("\\d{3,4}[*xX]\\d{3,4}")) {
            return size.replace('x', '*').replace('X', '*');
        }
        return "1920*1080";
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

    private boolean looksLikeAudioUrl(String value) {
        String decoded = URLDecoder.decode(value, StandardCharsets.UTF_8).toLowerCase();
        int query = decoded.indexOf('?');
        if (query >= 0) {
            decoded = decoded.substring(0, query);
        }
        return decoded.endsWith(".mp3") || decoded.endsWith(".wav") || decoded.endsWith(".ogg");
    }

    private String normalizeGender(String gender) {
        return "male".equalsIgnoreCase(gender) ? "male" : "female";
    }

    private String normalizeAudioFormat(String format) {
        return "wav".equalsIgnoreCase(format) ? "wav" : "mp3";
    }

    private void ensureApiKey() {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            throw new RuntimeException("请先配置 DASHSCOPE_API_KEY 或 dashscope.api-key");
        }
    }

    private void ensureDashScopeApiKey() {
        ensureApiKey();
    }

    private void ensureMiniMaxApiKey() {
        if (minimaxApiKey == null || minimaxApiKey.isBlank()) {
            throw new RuntimeException("请先配置 music.minimax.api-key 或 MINIMAX_API_KEY");
        }
    }

    private String normalizeBaseUrl(String value) {
        String baseUrl = value == null || value.isBlank() ? "https://api.minimaxi.com/v1" : value.trim();
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private byte[] hexToBytes(String hex) {
        if (hex.length() % 2 != 0) {
            throw new RuntimeException("MiniMax 返回的 hex 音频数据长度非法");
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int index = i * 2;
            bytes[i] = (byte) Integer.parseInt(hex.substring(index, index + 2), 16);
        }
        return bytes;
    }

    private Long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Path resolveUploadFile(String filePath) {
        String decoded = URLDecoder.decode(filePath, StandardCharsets.UTF_8).replace("\\", "/");
        if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
            throw new RuntimeException("不支持处理远程图片，请先保存到本地 uploads 目录");
        }
        if (decoded.startsWith("/uploads/")) {
            decoded = decoded.substring("/uploads/".length());
        } else if (decoded.startsWith("uploads/")) {
            decoded = decoded.substring("uploads/".length());
        }

        Path uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
        Path resolved = uploadRoot.resolve(decoded).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new RuntimeException("资源路径不在 uploads 目录内");
        }
        if (!Files.exists(resolved)) {
            throw new RuntimeException("资源文件不存在: " + filePath);
        }
        return resolved;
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

        return transparentCount / (double) (width * height) > 0.08 ? output : null;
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

    private String text(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return text.isBlank() ? fallback : text;
    }

    private String safeKey(String value) {
        String key = value == null ? "" : value.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        return key.isBlank() ? "generated_asset" : key;
    }
}
