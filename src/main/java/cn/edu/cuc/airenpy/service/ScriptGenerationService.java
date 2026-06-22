package cn.edu.cuc.airenpy.service;

/**
 * 根据项目的剧情节点、选项、角色与音频资源，生成 Ren'Py 脚本文本。
 *
 * <p>从 {@code AiAssistantController} 抽离：此前控制器直接注入 Node/Choice/Asset/Character
 * 四个 Repository 并在 {@code buildScript} 里编排脚本拼装，属于业务逻辑越层。</p>
 */
public interface ScriptGenerationService {

    /** 为指定项目生成完整的 Ren'Py 脚本。 */
    String buildScript(Long projectId);
}
