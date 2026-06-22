package cn.edu.cuc.airenpy.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 统一封装 uploads 目录的落盘、公开 URL 生成与安全的路径解析。
 *
 * <p>此前 {@code AssetGenerationServiceImpl}/{@code CharacterSpriteServiceImpl}/
 * {@code VoiceSynthesisServiceImpl} 各自重复实现「拼 {@code /uploads/...} URL、
 * 创建目录写文件、resolveUploadFile 路径越界校验」。现集中到此组件。</p>
 */
@Component
public class UploadStorage {

    public static final String PUBLIC_PREFIX = "/uploads/";

    @Value("${app.upload-dir:./data/uploads}")
    private String uploadDir;

    /** uploads 根目录的绝对规范化路径。 */
    public Path root() {
        return Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /** 在 uploads 下按相对分段创建(并返回)目录。 */
    public Path createDir(String... relativeParts) throws IOException {
        Path dir = Path.of(uploadDir).resolve(joinRelative(relativeParts));
        Files.createDirectories(dir);
        return dir;
    }

    /** 写入字节到 uploads 下指定目录的文件, 返回可供前端访问的 {@code /uploads/...} URL。 */
    public String storeBytes(byte[] data, String fileName, String... relativeParts) throws IOException {
        Path dir = createDir(relativeParts);
        Path file = dir.resolve(fileName);
        Files.write(file, data);
        return publicUrl(file);
    }

    /** 将磁盘文件路径转换为 {@code /uploads/...} 公开 URL。 */
    public String publicUrl(Path file) {
        Path relative = root().relativize(file.toAbsolutePath().normalize());
        return PUBLIC_PREFIX + relative.toString().replace("\\", "/");
    }

    /**
     * 把存储的 filePath(可能是 {@code /uploads/...} 或裸相对路径)解析为 uploads 内的真实文件,
     * 并做越界与存在性校验。远程 URL 不支持。
     */
    public Path resolveExisting(String filePath) {
        String decoded = URLDecoder.decode(filePath, StandardCharsets.UTF_8).replace("\\", "/");
        if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
            throw new RuntimeException("不支持处理远程图片，请先保存到本地 uploads 目录");
        }
        if (decoded.startsWith(PUBLIC_PREFIX)) {
            decoded = decoded.substring(PUBLIC_PREFIX.length());
        } else if (decoded.startsWith("uploads/")) {
            decoded = decoded.substring("uploads/".length());
        }

        Path uploadRoot = root();
        Path resolved = uploadRoot.resolve(decoded).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new RuntimeException("资源路径不在 uploads 目录内");
        }
        if (!Files.exists(resolved)) {
            throw new RuntimeException("资源文件不存在: " + filePath);
        }
        return resolved;
    }

    private Path joinRelative(String... relativeParts) {
        if (relativeParts == null || relativeParts.length == 0) {
            return Path.of("");
        }
        Path path = Path.of(relativeParts[0]);
        for (int i = 1; i < relativeParts.length; i++) {
            path = path.resolve(relativeParts[i]);
        }
        return path;
    }
}
