import api from './index'

export const aiAssistantApi = {
  generateSummary: (nodeId: number) =>
    api.post<{ summary: string }>('/ai-assistant/summary', { nodeId }),

  generateDialogue: (projectId: number, nodeId: number, characterKey: string, hint: string) =>
    api.post<{ text: string }>('/ai-assistant/dialogue', { projectId, nodeId, characterKey, hint }),

  generateNarration: (projectId: number, nodeId: number, hint: string) =>
    api.post<{ text: string }>('/ai-assistant/narration', { projectId, nodeId, hint }),

  generateImagePrompt: (projectId: number, description: string) =>
    api.post<{ prompt: string }>('/ai-assistant/image-prompt', { projectId, description })
}
