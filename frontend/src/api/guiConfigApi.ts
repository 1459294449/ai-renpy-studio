import api from './index'

export interface GuiConfig {
  id?: number
  projectId?: number
  showGameTitle: boolean
  gameVersion: string
  enableSound: boolean
  enableNotify: boolean
  enableVoice: boolean
  themeColor: string
  textColor: string
  dialogBgColor: string
  dialogBorderColor: string
  nameplateColor: string
  fontSize: number
  fontFamily: string
  nameplateFontSize: number
  mainMenuBg?: string
  dialogBoxImage?: string
  nameplateImage?: string
}

export const guiConfigApi = {
  getConfig: (projectId: number) => api.get<GuiConfig>(`/projects/${projectId}/gui-config`),
  updateConfig: (projectId: number, data: Partial<GuiConfig>) =>
    api.put<GuiConfig>(`/projects/${projectId}/gui-config`, data),
  resetConfig: (projectId: number) => api.delete<GuiConfig>(`/projects/${projectId}/gui-config`)
}
