import api from './index'

export type UserRole = 'ADMIN' | 'CUSTOMER'
export type UserStatus = 'ACTIVE' | 'DISABLED' | 'LOCKED'

export interface ManagedUser {
  id?: number
  username: string
  realName?: string
  email?: string
  phone?: string
  role?: UserRole
  status?: UserStatus
  avatar?: string
  lastLoginTime?: string
  createTime?: string
  updateTime?: string
}

export interface UserPayload extends Partial<ManagedUser> {
  username?: string
  password?: string
}

export const userApi = {
  getUsers: () => api.get<ManagedUser[]>('/users'),
  getUser: (id: number) => api.get<ManagedUser>(`/users/${id}`),
  createUser: (data: UserPayload) => api.post<ManagedUser>('/users', data),
  updateUser: (id: number, data: UserPayload) => api.put<ManagedUser>(`/users/${id}`, data),
  deleteUser: (id: number) => api.delete(`/users/${id}`)
}
