import { api } from './client.ts'

export interface LoginRequest {
  username: string
  password: string
}
/** Usuário logado (o token fica no cookie, nunca chega ao JS). */
export interface AuthUser {
  id: number
  username: string
}
export interface RegisterRequest {
  username: string
  email: string
  password: string
}
export interface RegisterResponse {
  id: number
  username: string
  email: string
}

export const authApi = {
  login: (data: LoginRequest) =>
    api<AuthUser>('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  register: (data: RegisterRequest) =>
    api<RegisterResponse>('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  logout: () => api<void>('/auth/logout', { method: 'POST' }),
  me: () => api<AuthUser>('/auth/me'),
}
