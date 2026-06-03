package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Asset;

import java.util.List;

public interface AssetService {
    List<Asset> findAll();
    List<Asset> findByProjectId(Long projectId);
    Asset findById(Long id);
    Asset create(Long projectId, Asset asset);
    void delete(Long id);
}
