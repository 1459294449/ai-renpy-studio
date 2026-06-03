import api from './index'

export interface Project {
  id?: number
  name: string
  description?: string
  settingText?: string
  coverImage?: string
  artStyle?: string
  narrativeStyle?: string
  ownerId?: number
  status?: 'active' | 'archived' | 'deleted'
  createdAt?: string
  updatedAt?: string
}

export const projectApi = {
  getProjects: () => api.get<Project[]>('/projects'),
  getProject: (id: number) => api.get<Project>(`/projects/${id}`),
  createProject: (data: Project) => api.post<Project>('/projects', data),
  updateProject: (id: number, data: Partial<Project>) => api.put<Project>(`/projects/${id}`, data),
  deleteProject: (id: number) => api.delete(`/projects/${id}`)
}
