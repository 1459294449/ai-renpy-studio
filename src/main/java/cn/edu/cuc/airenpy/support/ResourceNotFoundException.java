package cn.edu.cuc.airenpy.support;

/**
 * 资源不存在异常，由 GlobalExceptionHandler 映射为 HTTP 404。
 *
 * <p>用于在 Service 层表达「找不到目标资源」语义，使 Controller 无需为每个 not-found
 * 分支手写 {@code ResponseEntity.status(404)}，同时保持原有的 404 状态码契约不变。</p>
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
