<template>
  <el-select
    :model-value="modelValue"
    :placeholder="placeholder || '选择资源'"
    clearable
    filterable
    style="width: 100%"
    @update:model-value="onChange"
  >
    <el-option
      v-for="asset in filteredAssets"
      :key="asset.assetKey"
      :label="asset.assetName"
      :value="asset.assetKey"
    >
      <div class="asset-option">
        <el-icon v-if="asset.assetType === 'background'"><Picture /></el-icon>
        <el-icon v-else-if="asset.assetType === 'characterSprite'"><User /></el-icon>
        <el-icon v-else-if="asset.assetType === 'audio'"><Headset /></el-icon>
        <el-icon v-else><Document /></el-icon>
        <span class="asset-name">{{ asset.assetName }}</span>
        <el-tag size="small" type="info" class="asset-key">{{ asset.assetKey }}</el-tag>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Picture, User, Document, Headset } from '@element-plus/icons-vue'
import { useEditorStore } from '../../stores/editorStore'
import type { Asset } from '../../api/assetApi'

const props = defineProps<{
  modelValue: string | undefined
  type?: Asset['assetType']
  characterKey?: string
  placeholder?: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const editorStore = useEditorStore()

const filteredAssets = computed<Asset[]>(() => {
  let list = editorStore.assets as Asset[]
  if (props.type) {
    list = list.filter(a => a.assetType === props.type)
  }
  if (props.characterKey && props.type === 'characterSprite') {
    const key = props.characterKey
    list = list.filter(a => a.assetKey.startsWith(`${key}_`) || a.assetKey.includes(key))
  }
  return list
})

function onChange(value: string) {
  emit('update:modelValue', value)
}
</script>

<style scoped>
.asset-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.asset-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.asset-key {
  font-size: 11px;
}
</style>
