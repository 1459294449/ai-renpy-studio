import api from './index'

export interface Character {
  id?: number
  projectId: number
  characterKey: string
  displayName: string
  gender?: 'female' | 'male' | 'other' | ''
  description?: string
  personality?: string
  appearance?: string
  voicePrompt?: string
  voiceId?: string
  voiceSamplePath?: string
  createdAt?: string
  updatedAt?: string
}

export interface GenerateSpriteResult {
  imageUrl: string
  asset: any
  message: string
}

export interface GenerateExpressionSheetResult {
  sheets: any[]
  sprites: any[]
  message: string
}

export interface SplitExpressionSheetResult {
  sprites: any[]
  message: string
  count: number
}

export const characterApi = {
  getCharacters: (projectId: number) => api.get<Character[]>(`/characters/project/${projectId}`),
  createCharacter: (data: Character) => api.post<Character>('/characters', data),
  updateCharacter: (id: number, data: Character) => api.put<Character>(`/characters/${id}`, data),
  deleteCharacter: (id: number) => api.delete(`/characters/${id}`),
  generateSprite: (id: number) => api.post<GenerateSpriteResult>(`/characters/${id}/generate-sprite`, {}, { timeout: 180000 }),
  generateExpressionSheet: (id: number, data?: { expressions?: string[]; overwrite?: boolean; model?: string; size?: string }) =>
    api.post<GenerateExpressionSheetResult>(`/characters/${id}/generate-expression-sheet`, data || {}, { timeout: 600000 }),
  splitExpressionSheet: (id: number, data: { assetId: number; overwrite?: boolean; expressions?: string[]; columns?: number; rows?: number }) =>
    api.post<SplitExpressionSheetResult>(`/characters/${id}/split-expression-sheet`, data, { timeout: 180000 }),
  generateVoice: (id: number) => api.post<Character>(`/characters/${id}/generate-voice`, {}, { timeout: 180000 })
}
