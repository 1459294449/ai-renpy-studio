import api from './index'

export const exportApi = {
  generateScript: (projectId: number) => api.post<{script: string}>(`/projects/${projectId}/generate-script`),
  exportZip: (projectId: number) => api.post(`/projects/${projectId}/export`, {}, { responseType: 'blob' })
}

export interface BuildInfo {
  status: 'QUEUED' | 'BUILDING' | 'SUCCESS' | 'FAILED'
  message: string
  previewUrl: string | null
}

export const webBuildApi = {
  triggerBuild: (projectId: number) => api.post<BuildInfo>(`/projects/${projectId}/web-build`),
  getBuildStatus: (projectId: number) => api.get<BuildInfo>(`/projects/${projectId}/web-build/status`)
}

