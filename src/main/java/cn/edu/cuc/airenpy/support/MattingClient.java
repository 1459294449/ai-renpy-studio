package cn.edu.cuc.airenpy.support;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 调用独立的 Python 抠图微服务 (FastAPI + rembg/isnet-anime)。
 *
 * <p>微服务不可用(未配置/未就绪/超时)时返回 {@code null}, 由调用方回退到内置算法。</p>
 */
@Component
public class MattingClient {

    @Value("${matting.service.url:}")
    private String mattingServiceUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public boolean isConfigured() {
        return mattingServiceUrl != null && !mattingServiceUrl.isBlank();
    }

    /**
     * 调用微服务去背。成功返回去背 PNG 字节；不可用或出错返回 {@code null}。
     */
    public byte[] removeBackground(byte[] input) {
        if (!isConfigured() || input == null || input.length == 0) {
            return null;
        }
        try {
            String endpoint = mattingServiceUrl.replaceAll("/+$", "") + "/remove-bg";
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                // uvicorn 不支持 h2c, 强制 HTTP/1.1
                .version(HttpClient.Version.HTTP_1_1)
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/octet-stream")
                .POST(HttpRequest.BodyPublishers.ofByteArray(input))
                .build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= 300) {
                return null;
            }
            return response.body();
        } catch (Exception e) {
            return null;
        }
    }
}
