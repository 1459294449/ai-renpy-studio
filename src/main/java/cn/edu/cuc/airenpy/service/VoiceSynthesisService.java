package cn.edu.cuc.airenpy.service;

import cn.edu.cuc.airenpy.entity.Asset;
import cn.edu.cuc.airenpy.entity.Character;
import cn.edu.cuc.airenpy.entity.Node;

public interface VoiceSynthesisService {
    Character generateCharacterVoice(Long characterId);
    Node generateBlockVoice(Long nodeId, int blockIndex);
    Asset synthesizeToAsset(Long projectId, String assetKey, String assetName, String text, String voiceId, String prompt);
}
