package cn.edu.cuc.airenpy.repository;

import cn.edu.cuc.airenpy.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByProjectId(Long projectId);
    Asset findByProjectIdAndAssetKey(Long projectId, String assetKey);
}
