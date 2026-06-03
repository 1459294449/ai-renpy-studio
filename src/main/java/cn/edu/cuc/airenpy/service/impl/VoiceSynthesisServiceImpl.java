package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.entity.Node;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.repository.CharacterRepository;
import cn.edu.cuc.airenpy.repository.NodeRepository;
import cn.edu.cuc.airenpy.service.VoiceSynthesisService;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisAudioFormat;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisParam;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesizer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class VoiceSynthesisServiceImpl implements VoiceSynthesisService {

    private static final String MODEL = "cosyvoice-v3.5-flash";
    private static final String DEFAULT_NARRATOR_PROMPT = "温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。";
    private static final String VOICE_PREVIEW_TEXT = "初次见面，我会用这个声音陪你走完接下来的故事。";

    @Value("${dashscope.api-key:${DASHSCOPE_API_KEY:}}")
    private String dashScopeApiKey;

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private NodeRepository nodeRepository;

    @Autowired
    private AssetRepository assetRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public Character generateCharacterVoice(Long characterId) {
        Character character = characterRepository.findById(characterId).orElse(null);
        if (character == null) {
            throw new RuntimeException("角色不存在");
        }
        ensureApiKey();

        String prompt = normalizePrompt(character.getVoicePrompt(), character);
        String voiceId = createVoiceFromPrompt(prompt, voicePrefix(character));
        character.setVoicePrompt(prompt);
        character.setVoiceId(voiceId);

        Asset sample = synthesizeToAsset(
            character.getProjectId(),
            "voice_sample_" + safeKey(character.getCharacterKey()),
            character.getDisplayName() + " 音色示例",
            "我是" + character.getDisplayName() + "。",
            voiceId,
            prompt
        );
        character.setVoiceSamplePath(sample.getFilePath());
        character.setUpdatedAt(LocalDateTime.now());
        return characterRepository.save(character);
    }

    @Override
    public Node generateBlockVoice(Long nodeId, int blockIndex) {
        Node node = nodeRepository.findById(nodeId).orElse(null);
        if (node == null || node.getBlocks() == null || blockIndex < 0 || blockIndex >= node.getBlocks().size()) {
            throw new RuntimeException("内容块不存在");
        }

        Node.ContentBlock block = node.getBlocks().get(blockIndex);
        if (!"say".equals(block.getType()) && !"narration".equals(block.getType())) {
            throw new RuntimeException("只有对白和旁白可以生成语音");
        }
        if (block.getText() == null || block.getText().trim().isEmpty()) {
            throw new RuntimeException("请先填写文本内容");
        }

        Character speaker = resolveSpeaker(node.getProjectId(), block);
        if (speaker.getVoiceId() == null || speaker.getVoiceId().isBlank()) {
            speaker = generateCharacterVoice(speaker.getId());
        }

        String blockKey = node.getId() + "_" + blockIndex + "_" + System.currentTimeMillis();
        String assetKey = ("voice_" + blockKey).replaceAll("[^a-zA-Z0-9_]", "_");
        Asset asset = synthesizeToAsset(
            node.getProjectId(),
            assetKey,
            ("narration".equals(block.getType()) ? "旁白" : speaker.getDisplayName()) + " 语音",
            block.getText(),
            speaker.getVoiceId(),
            speaker.getVoicePrompt()
        );

        block.setVoiceAssetKey(asset.getAssetKey());
        block.setVoiceFilePath(asset.getFilePath());
        node.setUpdatedAt(LocalDateTime.now());
        return nodeRepository.save(node);
    }

    @Override
    public Asset synthesizeToAsset(Long projectId, String assetKey, String assetName, String text, String voiceId, String prompt) {
        ensureApiKey();
        try {
            SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                .apiKey(dashScopeApiKey)
                .model(MODEL)
                .build();
            param.setVoice(voiceId);
            param.setFormat(SpeechSynthesisAudioFormat.MP3_24000HZ_MONO_256KBPS);
            ByteBuffer audioBuffer = new SpeechSynthesizer(param, null).call(text);
            byte[] audio = toByteArray(audioBuffer);

            Path relative = Path.of("generated", "voices", projectId.toString());
            Path dir = Path.of(uploadDir).resolve(relative);
            Files.createDirectories(dir);
            String fileName = assetKey + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + ".mp3";
            Path file = dir.resolve(fileName);
            Files.write(file, audio);

            Asset asset = new Asset();
            asset.setProjectId(projectId);
            asset.setAssetKey(assetKey);
            asset.setAssetName(assetName);
            asset.setAssetType("audio");
            asset.setFilePath("/uploads/" + relative.toString().replace("\\", "/") + "/" + fileName);
            asset.setPrompt(prompt);
            return assetRepository.save(asset);
        } catch (Exception e) {
            throw new RuntimeException("语音合成失败: " + e.getMessage(), e);
        }
    }

    private Character resolveSpeaker(Long projectId, Node.ContentBlock block) {
        if ("narration".equals(block.getType())) {
            return ensureNarrator(projectId);
        }
        Character character = characterRepository.findByProjectIdAndCharacterKey(projectId, block.getCharacterKey());
        if (character == null) {
            throw new RuntimeException("未找到对白角色: " + block.getCharacterKey());
        }
        return character;
    }

    private Character ensureNarrator(Long projectId) {
        Character narrator = characterRepository.findByProjectIdAndCharacterKey(projectId, "narrator");
        if (narrator != null) return narrator;

        narrator = new Character();
        narrator.setProjectId(projectId);
        narrator.setCharacterKey("narrator");
        narrator.setDisplayName("旁白");
        narrator.setDescription("系统默认旁白音色");
        narrator.setVoicePrompt(DEFAULT_NARRATOR_PROMPT);
        return characterRepository.save(narrator);
    }

    private String normalizePrompt(String prompt, Character character) {
        if (prompt != null && !prompt.isBlank()) {
            return prompt.trim();
        }
        if ("narrator".equals(character.getCharacterKey())) {
            return DEFAULT_NARRATOR_PROMPT;
        }
        throw new RuntimeException("请先为角色填写音色 Prompt");
    }

    private String createVoiceFromPrompt(String prompt, String prefix) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", "voice-enrollment");
            Map<String, Object> input = new LinkedHashMap<>();
            input.put("action", "create_voice");
            input.put("target_model", MODEL);
            input.put("voice_prompt", prompt);
            input.put("preview_text", VOICE_PREVIEW_TEXT);
            input.put("prefix", prefix);
            input.put("language_hints", java.util.List.of("zh"));
            payload.put("input", input);

            Map<String, Object> parameters = new LinkedHashMap<>();
            parameters.put("sample_rate", 24000);
            parameters.put("response_format", "wav");
            payload.put("parameters", parameters);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/services/audio/tts/customization"))
                .header("Authorization", "Bearer " + dashScopeApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new RuntimeException(response.body());
            }
            JsonNode root = objectMapper.readTree(response.body());
            String voiceId = firstText(root, "voice_id", "voiceId");
            if (voiceId == null || voiceId.isBlank()) {
                throw new RuntimeException("声音设计接口未返回 voice_id: " + response.body());
            }
            return voiceId;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("声音设计失败: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("声音设计失败: " + e.getMessage(), e);
        }
    }

    private byte[] toByteArray(ByteBuffer buffer) {
        ByteBuffer copy = buffer.asReadOnlyBuffer();
        byte[] bytes = new byte[copy.remaining()];
        copy.get(bytes);
        return bytes;
    }

    private String firstText(JsonNode node, String... names) {
        if (node == null) return null;
        for (String name : names) {
            JsonNode found = node.findValue(name);
            if (found != null && found.isTextual()) return found.asText();
        }
        return null;
    }

    private void ensureApiKey() {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            throw new RuntimeException("请先配置 DASHSCOPE_API_KEY 或 dashscope.api-key");
        }
    }

    private String safeKey(String value) {
        return value == null ? "character" : value.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    private String voicePrefix(Character character) {
        String source = character.getCharacterKey();
        if (source == null || source.isBlank()) {
            source = "voice" + character.getId();
        }
        String prefix = source.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (prefix.isBlank()) {
            prefix = "voice" + character.getId();
        }
        if (!java.lang.Character.isLetter(prefix.charAt(0))) {
            prefix = "v" + prefix;
        }
        return prefix.length() > 10 ? prefix.substring(0, 10) : prefix;
    }

}
