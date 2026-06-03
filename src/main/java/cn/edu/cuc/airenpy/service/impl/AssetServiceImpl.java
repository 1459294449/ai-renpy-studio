package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.repository.AssetRepository;
import cn.edu.cuc.airenpy.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetServiceImpl implements AssetService {

    @Autowired
    private AssetRepository assetRepository;

    @Override
    public List<Asset> findAll() {
        return assetRepository.findAll();
    }

    @Override
    public List<Asset> findByProjectId(Long projectId) {
        return assetRepository.findByProjectId(projectId);
    }

    @Override
    public Asset findById(Long id) {
        return assetRepository.findById(id).orElse(null);
    }

    @Override
    public Asset create(Long projectId, Asset asset) {
        asset.setProjectId(projectId);
        return assetRepository.save(asset);
    }

    @Override
    public void delete(Long id) {
        assetRepository.deleteById(id);
    }
}
