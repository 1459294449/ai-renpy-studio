package cn.edu.cuc.airenpy.support;

import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 内置(无外部依赖)的图片去背算法: 先判断是否已有足够透明背景, 否则尝试去除棋盘格背景,
 * 最后用边缘颜色泛洪移除纯色背景。作为抠图微服务不可用时的回退实现。
 *
 * <p>此前在 {@code AssetGenerationServiceImpl} 与 {@code CharacterSpriteServiceImpl} 中
 * 几乎逐行重复约 200 行, 现统一到此组件。</p>
 */
@Component
public class ImageBackgroundRemover {

    /** 返回去背后的透明 ARGB 图。 */
    public BufferedImage removeBackground(BufferedImage source) {
        if (hasEnoughTransparentBackground(source)) {
            return copyAsArgb(source);
        }
        BufferedImage checkerRemoved = removeCheckerboardBackground(source);
        if (checkerRemoved != null) {
            return checkerRemoved;
        }
        return removeSpriteBackground(source);
    }

    /** 判断图片是否包含足够的不透明内容(用于过滤空白裁切单元)。 */
    public boolean hasContent(BufferedImage source) {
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

    public boolean hasEnoughTransparentBackground(BufferedImage source) {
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

    public BufferedImage copyAsArgb(BufferedImage source) {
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
}
