import api from './index'

export interface StoryBible {
  id?: number
  projectId: number
  category: 'character' | 'world' | 'event' | 'custom' | 'artStyle' | 'narrativeStyle'
  entryKey: string
  content: string
  triggerKeywords?: string
  createdAt?: string
  updatedAt?: string
}

export const storyBibleApi = {
  getAll: (projectId: number) => api.get<StoryBible[]>(`/story-bible/project/${projectId}`),
  getByCategory: (projectId: number, category: string) =>
    api.get<StoryBible[]>(`/story-bible/project/${projectId}/category/${category}`),
  create: (data: StoryBible) => api.post<StoryBible>('/story-bible', data),
  update: (id: number, data: StoryBible) => api.put<StoryBible>(`/story-bible/${id}`, data),
  delete: (id: number) => api.delete(`/story-bible/${id}`)
}
