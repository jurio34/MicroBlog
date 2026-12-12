import { createContext, useContext } from 'react'
import type { AuthUser, LoginRequest, RegisterRequest } from '../api/auth.ts'

export interface AuthContextValue {
  user: AuthUser | null
  /** true enquanto pergunta ao backend (/auth/me) se já existe sessão. */
  loading: boolean
  isAuthenticated: boolean
  login: (data: LoginRequest) => Promise<void>
  register: (data: RegisterRequest) => Promise<void>
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth precisa estar dentro de <AuthProvider>')
  return ctx
}
