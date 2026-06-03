import api from './index'

export interface ContentBlock {
  type: 'scene' | 'show' | 'hide' | 'music' | 'say' | 'narration'
  assetKey?: string
  characterKey?: string
  position?: 'left' | 'center' | 'right'
  spriteSize?: 'small' | 'medium' | 'large'
  transition?: string
  text?: string
  musicAction?: 'play' | 'stop'
  voiceAssetKey?: string
  voiceFilePath?: string
}

/**
 * 立绘大小比例配置
 * - small:  占背景高度 1/3 (约33%)
 * - medium: 占背景高度 2/3 (约67%，默认)
 * - large:  占背景高度 3/4 (约75%)
 */
export const SPRITE_SIZE_RATIOS: Record<Required<ContentBlock>['spriteSize'], number> = {
  small: 0.333,
  medium: 0.667,
  large: 0.75
}

export const DEFAULT_SPRITE_SIZE: Required<ContentBlock>['spriteSize'] = 'medium'

export interface Node {
  id?: number
  projectId: number
  title: string
  labelName: string
  nodeType: 'start' | 'normal' | 'ending'
  summary?: string
  blocks: ContentBlock[]
  positionX?: number
  positionY?: number
  createdAt?: string
  updatedAt?: string
}

export const nodeApi = {
  getNodes: (projectId: number) => api.get<Node[]>(`/nodes/project/${projectId}`),
  getNode: (id: number) => api.get<Node>(`/nodes/${id}`),
  createNode: (data: Node) => api.post<Node>('/nodes', data),
  updateNode: (id: number, data: Node) => api.put<Node>(`/nodes/${id}`, data),
  deleteNode: (id: number) => api.delete(`/nodes/${id}`),
  aiContinue: (nodeId: number) => api.post<{content: string}>(`/nodes/${nodeId}/ai/continue`),
  generateBlockVoice: (nodeId: number, blockIndex: number) =>
    api.post<Node>(`/nodes/${nodeId}/blocks/${blockIndex}/generate-voice`, {}, { timeout: 180000 })
}
