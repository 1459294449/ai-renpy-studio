package cn.edu.cuc.airenpy.config;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * 随 Spring Boot 后端一起启动/停止 Python 抠图微服务 (FastAPI + rembg)。
 *
 * - 后端启动就绪后, 自动以 uvicorn 方式拉起微服务;
 * - 后端关闭时, 一并停止该进程;
 * - 若目标端口已有服务在跑(用户手动启动过), 则跳过, 避免端口冲突;
 * - 通过 matting.service.auto-start=false 可关闭此功能。
 */
@Component
public class MattingServiceLauncher {

    private static final Logger log = LoggerFactory.getLogger(MattingServiceLauncher.class);

    @Value("${matting.service.auto-start:false}")
    private boolean autoStart;

    @Value("${matting.service.dir:./services/matting}")
    private String serviceDir;

    @Value("${matting.service.host:127.0.0.1}")
    private String host;

    @Value("${matting.service.port:8500}")
    private int port;

    @Value("${matting.service.python:}")
    private String pythonExecutable;

    @Value("${matting.service.model:isnet-anime}")
    private String model;

    private Process process;

    @EventListener(ApplicationReadyEvent.class)
    public void startMattingService() {
        if (!autoStart) {
            log.info("[matting] auto-start 已关闭, 跳过启动抠图微服务");
            return;
        }

        Path workingDir = Path.of(serviceDir).toAbsolutePath().normalize();
        if (!Files.exists(workingDir.resolve("app.py"))) {
            log.warn("[matting] 未找到 {}\\app.py, 跳过启动抠图微服务", workingDir);
            return;
        }

        if (isPortInUse(host, port)) {
            log.info("[matting] 检测到 {}:{} 已有服务, 跳过自动启动", host, port);
            return;
        }

        String python = resolvePython(workingDir);
        try {
            ProcessBuilder builder = new ProcessBuilder(
                python, "-m", "uvicorn", "app:app",
                "--host", host, "--port", String.valueOf(port)
            );
            builder.directory(workingDir.toFile());
            builder.environment().put("REMBG_MODEL", model);
            builder.redirectErrorStream(true);
            builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);

            process = builder.start();
            log.info("[matting] 已启动抠图微服务: {} (python={}, model={}, http://{}:{})",
                workingDir, python, model, host, port);
        } catch (IOException e) {
            log.error("[matting] 启动抠图微服务失败: {} (后端将回退到内置抠图算法)", e.getMessage());
        }
    }

    @PreDestroy
    public void stopMattingService() {
        if (process == null || !process.isAlive()) {
            return;
        }
        log.info("[matting] 正在停止抠图微服务...");
        process.destroy();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
        }
        log.info("[matting] 抠图微服务已停止");
    }

    /** 选择 python 可执行文件: 显式配置 > 项目内 .venv > 系统 python。 */
    private String resolvePython(Path workingDir) {
        if (pythonExecutable != null && !pythonExecutable.isBlank()) {
            return pythonExecutable;
        }
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        Path venvPython = windows
            ? workingDir.resolve(".venv").resolve("Scripts").resolve("python.exe")
            : workingDir.resolve(".venv").resolve("bin").resolve("python");
        if (Files.exists(venvPython)) {
            return venvPython.toString();
        }
        return windows ? "python" : "python3";
    }

    private boolean isPortInUse(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 800);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
