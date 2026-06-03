package cn.edu.cuc.airenpy.service;

import java.util.Map;

public interface RenpyWebBuildService {
    Map<String, Object> buildWebVersion(Long projectId);
    Map<String, Object> getBuildStatusInfo(Long projectId);
}
