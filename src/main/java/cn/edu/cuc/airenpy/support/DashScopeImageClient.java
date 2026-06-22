package cn.edu.cuc.airenpy.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 封装阿里云 DashScope 文生图调用: 同时支持 wan2.7 多模态生成与旧版 wanx2.1 text2image(异步轮询)。
 *
 * <p>此前在 {@code AssetGenerationServiceImpl} 与 {@code CharacterSpriteServiceImpl} 中重复实现
 * (postJson / buildPayload / pollTask / firstImageUrl / download 等)。现统一到此客户端。</p>
 */
@Component
public class DashScopeImageClient {

    private static final String API_BASE = "https://dashscope.aliyuncs.com/api/v1";
    private static final int MAX_POLL_ATTEMPTS = 30;

    @Value("${dashscope.api-key:${DASHSCOPE_API_KEY:}}")
    private String dashScopeApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    /** 生成图片并返回其字节内容。 */
    public byte[] generateImageBytes(String prompt, String model, String size, boolean enableSequential)
            throws IOException, InterruptedException {
        ensureApiKey();
        String imageUrl = requestImageUrl(prompt, model, size, enableSequential);
        return download(imageUrl);
    }

    /** 下载任意 URL 的字节内容(图片/音频通用)。 */
    public byte[] download(String fileUrl) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(fileUrl)).GET().build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() >= 300) {
            throw new RuntimeException("下载生成文件失败，HTTP " + response.statusCode());
        }
        return response.body();
    }

    public void ensureApiKey() {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            throw new RuntimeException("请先配置 DASHSCOPE_API_KEY 或 dashscope.api-key");
        }
    }

    private String requestImageUrl(String prompt, String model, String size, boolean enableSequential)
            throws IOException, InterruptedException {
        if (model != null && model.startsWith("wan2.7")) {
            JsonNode response = postJson(
                API_BASE + "/services/aigc/multimodal-generation/generation",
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
            API_BASE + "/services/aigc/text2image/image-synthesis",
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
                .uri(URI.create(API_BASE + "/tasks/" + taskId))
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
}
