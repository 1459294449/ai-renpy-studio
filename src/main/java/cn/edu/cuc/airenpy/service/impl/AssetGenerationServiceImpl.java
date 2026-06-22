package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.repository.ProjectRepository;
import cn.edu.cuc.airenpy.repository.UserRepository;
import cn.edu.cuc.airenpy.service.AssetGenerationService;
import cn.edu.cuc.airenpy.service.AssetService;
import cn.edu.cuc.airenpy.support.DashScopeImageClient;
import cn.edu.cuc.airenpy.support.ImageBackgroundRemover;
import cn.edu.cuc.airenpy.support.MattingClient;
import cn.edu.cuc.airenpy.support.ResourceNotFoundException;
import cn.edu.cuc.airenpy.support.UploadStorage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AssetGenerationServiceImpl implements AssetGenerationService {

    private static final String DASHSCOPE_API_BASE = "https://dashscope.aliyuncs.com/api/v1";

    @Autowired
    private AssetService assetService;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DashScopeImageClient dashScopeImageClient;

    @Autowired
    private ImageBackgroundRemover backgroundRemover;

    @Autowired
    private MattingClient mattingClient;

    @Autowired
    private UploadStorage uploadStorage;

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

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    // 画廊立绘去背: 后台单线程串行生成, 避免阻塞请求与抢占 CPU
    private final ExecutorService cutoutExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gallery-cutout");
        t.setDaemon(true);
        return t;
    });
    private final Set<String> cutoutInFlight = ConcurrentHashMap.newKeySet();

    @Override
    public List<Asset> getGallery(int limit) {
        List<Asset> assets = findAdminGalleryAssets();
        if (assets.size() > limit) {
            assets = assets.subList(0, limit);
        }
        List<Asset> gallery = new ArrayList<>(assets.size());
        for (Asset asset : assets) {
            if ("characterSprite".equals(asset.getAssetType())) {
                gallery.add(copyForGallery(asset, prepareGalleryCutoutUrl(asset)));
            } else {
                gallery.add(asset);
            }
        }
        return gallery;
    }

    @Override
    public Asset removeBackground(Long id) throws IOException {
        Asset asset = assetRepository.findById(id).orElse(null);
        if (asset == null) {
            throw new ResourceNotFoundException("资源不存在");
        }
        if (!"characterSprite".equals(asset.getAssetType()) && !"otherImage".equals(asset.getAssetType())) {
            throw new RuntimeException("仅支持图片资源抠图");
        }
        if (asset.getFilePath() == null || asset.getFilePath().isBlank()) {
            throw new RuntimeException("资源没有文件路径");
        }

        Path imagePath = uploadStorage.resolveExisting(asset.getFilePath());

        // 优先调用 Python 抠图微服务 (rembg + isnet-anime), 能正确保留人脸
        byte[] remote = mattingClient.removeBackground(Files.readAllBytes(imagePath));
        if (remote != null && remote.length > 0) {
            Files.write(imagePath, remote);
            return assetRepository.save(asset);
        }

        // 微服务不可用时回退到内置颜色泛洪算法
        BufferedImage source = ImageIO.read(imagePath.toFile());
        if (source == null) {
            throw new RuntimeException("资源不是有效图片");
        }
        BufferedImage output = backgroundRemover.removeBackground(source);
        ImageIO.write(output, "png", imagePath.toFile());
        return assetRepository.save(asset);
    }

    @Override
    public Asset generateBackground(Map<String, Object> request) {
        Long projectId = toLong(request.get("projectId"));
        if (projectId == null) {
            throw new RuntimeException("缺少 projectId");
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
        return assetRepository.save(asset);
    }

    @Override
    public Asset generateMusic(Map<String, Object> request) {
        Long projectId = toLong(request.get("projectId"));
        if (projectId == null) {
            throw new RuntimeException("缺少 projectId");
        }

        String prompt = text(request.get("prompt"), "");
        String lyrics = text(request.get("lyrics"), "");
        if (prompt.isBlank() && lyrics.isBlank()) {
            throw new RuntimeException("prompt 和 lyrics 至少填写一个");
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
        return assetRepository.save(asset);
    }

    private String prepareGalleryCutoutUrl(Asset asset) {
        String filePath = asset.getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return filePath;
        }
        Path original;
        try {
            original = uploadStorage.resolveExisting(filePath);
        } catch (Exception e) {
            return filePath;
        }
        Path cutout = cutoutPathFor(original);
        if (Files.exists(cutout)) {
            return uploadStorage.publicUrl(cutout);
        }
        scheduleCutout(original, cutout);
        return filePath;
    }

    private void scheduleCutout(Path original, Path cutout) {
        if (!mattingClient.isConfigured()) {
            return;
        }
        String key = cutout.toString();
        if (!cutoutInFlight.add(key)) {
            return;
        }
        cutoutExecutor.submit(() -> {
            try {
                byte[] removed = mattingClient.removeBackground(Files.readAllBytes(original));
                if (removed != null && removed.length > 0) {
                    Files.write(cutout, removed);
                }
            } catch (Exception ignore) {
                // 失败(如微服务未就绪/模型下载中): 下次画廊加载会再次触发
            } finally {
                cutoutInFlight.remove(key);
            }
        });
    }

    private Path cutoutPathFor(Path original) {
        String name = original.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot >= 0 ? name.substring(0, dot) : name;
        return original.getParent().resolve(base + ".nobg.png");
    }

    private Asset copyForGallery(Asset asset, String filePath) {
        Asset copy = new Asset();
        copy.setId(asset.getId());
        copy.setProjectId(asset.getProjectId());
        copy.setAssetKey(asset.getAssetKey());
        copy.setAssetName(asset.getAssetName());
        copy.setAssetType(asset.getAssetType());
        copy.setFilePath(filePath);
        copy.setPrompt(asset.getPrompt());
        copy.setCreatedAt(asset.getCreatedAt());
        return copy;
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
            .filter(asset -> "background".equals(asset.getAssetType())
                || "characterSprite".equals(asset.getAssetType())
                || "otherImage".equals(asset.getAssetType()))
            .filter(asset -> {
                if (!"characterSprite".equals(asset.getAssetType())) return true;
                String key = asset.getAssetKey();
                return key != null && key.endsWith("_normal");
            })
            .sorted(
                Comparator.comparingInt(this::galleryTypePriority)
                    .thenComparing(Asset::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            )
            .toList();
    }

    private int galleryTypePriority(Asset asset) {
        if ("characterSprite".equals(asset.getAssetType())) return 0;
        if ("background".equals(asset.getAssetType())) return 1;
        return 2;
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
        try {
            byte[] image = dashScopeImageClient.generateImageBytes(prompt, model, size, enableSequential);
            String fileName = safeKey(assetKey) + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + ".png";
            return uploadStorage.storeBytes(image, fileName, "generated", "images", projectId.toString());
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
            String fileName = safeKey(assetKey) + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + "." + format;
            return uploadStorage.storeBytes(audio, fileName, "generated", "music", projectId.toString());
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
        return dashScopeImageClient.download(audioUrl);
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
            return dashScopeImageClient.download(audioUrl);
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
        ensureApiKey();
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
