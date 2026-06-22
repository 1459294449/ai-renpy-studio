package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Asset;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 资源的画廊取数、抠图、AI 文生图 / 音乐生成等业务。
 *
 * <p>从 {@code AssetController} 抽离出来：此前控制器直接持有 DashScope / MiniMax HTTP 客户端、
 * 抠图微服务调用、图像泛洪算法与文件落盘逻辑，职责严重超载。现统一收敛到本 Service。</p>
 */
public interface AssetGenerationService {

    /** 首页画廊取数（立绘自动去背缓存），返回处理后的资源列表。 */
    List<Asset> getGallery(int limit);

    /** 对已有图片资源抠图（优先微服务，回退内置算法）并写回磁盘。 */
    Asset removeBackground(Long id) throws IOException;

    /** AI 文生图生成背景图并入库。 */
    Asset generateBackground(Map<String, Object> request);

    /** AI 生成音乐并入库。 */
    Asset generateMusic(Map<String, Object> request);
}
