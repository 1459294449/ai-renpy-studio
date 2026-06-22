package cn.edu.cuc.airenpy.support;

import cn.edu.cuc.airenpy.entity.Project;
import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.repository.ProjectRepository;
import cn.edu.cuc.airenpy.repository.UserRepository;
import cn.edu.cuc.airenpy.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 统一的项目访问鉴权组件。
 *
 * <p>此前 {@code checkProjectOwnership} 与 {@code isPublicAdminDemoProject} 这两段逻辑被逐字
 * 复制在多个 Controller 中（NodeController / ChoiceController / CharacterController /
 * AssetController），改一处需改多处。现统一收敛到这里，Controller 只需注入本组件调用。</p>
 */
@Component
public class ProjectAccessGuard {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 校验当前登录用户（来自 JWT 注入的 request 属性）是否有权访问该项目，无权则抛异常。
     */
    public void checkOwnership(Long projectId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        projectService.findByIdForUser(projectId, userId, role);
    }

    /**
     * 是否为管理员示例项目（首页 Demo / 画廊），此类项目对外公开只读，免登录可访问。
     */
    public boolean isPublicAdminDemoProject(Long projectId) {
        if (!Long.valueOf(1L).equals(projectId)) {
            return false;
        }
        User admin = userRepository.findByUsername("admin").orElse(null);
        Project project = projectRepository.findById(projectId).orElse(null);
        return admin != null && project != null && admin.getId() != null
                && admin.getId().equals(project.getOwnerId());
    }

    /**
     * 常见组合：公开示例项目直接放行，否则校验归属权限。
     */
    public void checkAccess(Long projectId, HttpServletRequest request) {
        if (!isPublicAdminDemoProject(projectId)) {
            checkOwnership(projectId, request);
        }
    }
}
