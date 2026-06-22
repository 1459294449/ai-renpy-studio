package cn.edu.cuc.airenpy.service;

import java.io.IOException;
import java.util.Map;

/**
 * 角色立绘 / 表情合集的 AI 生成与切分业务。
 *
 * <p>此前这些逻辑（调用 DashScope 文生图、下载图片、抠图、落盘、写 assets 表）全部堆在
 * {@code CharacterController} 中，导致控制器臃肿且无事务保护。现下沉到 Service 层，
 * 多步写库操作以 {@code @Transactional} 保证原子性，避免「文件已写、数据库记录丢失」。</p>
 */
public interface CharacterSpriteService {

    /** 生成单张默认立绘并入库，返回与原接口一致的响应体。 */
    Map<String, Object> generateSprite(Long characterId, Map<String, Object> request)
            throws IOException, InterruptedException;

    /** 生成表情合集、切分为多张表情立绘并入库。 */
    Map<String, Object> generateExpressionSheet(Long characterId, Map<String, Object> request)
            throws IOException, InterruptedException;

    /** 对已有的表情合集图片重新切分入库。 */
    Map<String, Object> splitExpressionSheet(Long characterId, Map<String, Object> request)
            throws IOException;
}
