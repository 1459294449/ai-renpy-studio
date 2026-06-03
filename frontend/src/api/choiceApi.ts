import api from './index'

export interface Choice {
  id?: number
  projectId: number
  sourceNodeId: number
  targetNodeId: number | null
  choiceText?: string | null
  sortOrder?: number
}

export const choiceApi = {
  getChoices: (nodeId: number) => api.get<Choice[]>(`/choices/node/${nodeId}`),
  createChoice: (data: Choice) => api.post<Choice>('/choices', data),
  updateChoice: (id: number, data: Choice) => api.put<Choice>(`/choices/${id}`, data),
  deleteChoice: (id: number) => api.delete(`/choices/${id}`)
}
