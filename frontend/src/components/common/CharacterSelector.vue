<template>
  <el-select
    :model-value="modelValue"
    :placeholder="placeholder || '选择角色'"
    clearable
    filterable
    style="width: 100%"
    @update:model-value="onChange"
  >
    <el-option
      v-for="character in editorStore.characters"
      :key="character.characterKey"
      :label="character.displayName"
      :value="character.characterKey"
    >
      <div class="character-option">
        <el-avatar :size="24">
          <el-icon><UserFilled /></el-icon>
        </el-avatar>
        <span class="character-name">{{ character.displayName }}</span>
        <el-tag size="small" type="info" class="character-key">{{ character.characterKey }}</el-tag>
      </div>
    </el-option>
  </el-select>
</template>

<script setup lang="ts">
import { UserFilled } from '@element-plus/icons-vue'
import { useEditorStore } from '../../stores/editorStore'

defineProps<{
  modelValue: string | undefined
  placeholder?: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const editorStore = useEditorStore()

function onChange(value: string) {
  emit('update:modelValue', value)
}
</script>

<style scoped>
.character-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.character-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.character-key {
  font-size: 11px;
}
</style>
