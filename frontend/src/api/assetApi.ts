import api from './index'

export interface Asset {
  id?: number
  projectId: number
  assetKey: string
  assetName: string
  assetType: 'background' | 'characterSprite' | 'otherImage' | 'audio'
  filePath?: string
  prompt?: string
  createdAt?: string
}

export const assetApi = {
  getAssets: (projectId: number) => api.get<Asset[]>(`/assets/project/${projectId}`),
  createAsset: (data: Asset) => api.post<Asset>('/assets', data),
  updateAsset: (id: number, data: Asset) => api.put<Asset>(`/assets/${id}`, data),
  deleteAsset: (id: number) => api.delete(`/assets/${id}`),
  removeBackground: (id: number) => api.post<Asset>(`/assets/${id}/remove-background`, {}, { timeout: 180000 }),
  aiGenerateBackground: (data: {
    prompt: string; assetKey: string; assetName: string; projectId: number;
    model?: string; size?: string; enableSequential?: boolean
  }) => api.post<Asset>('/assets/ai-generate', data),
  aiGenerateMusic: (data: {
    prompt: string; assetKey: string; assetName: string; projectId: number;
    lyrics?: string; gender?: string; model?: string; format?: string
  }) => api.post<Asset>('/assets/ai-generate-music', data, { timeout: 180000 })
}
