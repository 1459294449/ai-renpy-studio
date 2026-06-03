import api from './index'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  displayName?: string
  email?: string
}

export interface LoginResponse {
  token: string
  user: {
    id: number
    username: string
    displayName: string
    role: 'ADMIN' | 'USER'
  }
}

export const authApi = {
  login: (data: LoginRequest) => api.post<LoginResponse>('/auth/login', data),
  register: (data: RegisterRequest) => api.post('/auth/register', data),
  getMe: () => api.get<LoginResponse['user']>('/auth/me')
}

