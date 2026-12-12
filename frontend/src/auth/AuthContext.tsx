import { useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { authApi } from '../api/auth.ts'
import type { AuthUser, LoginRequest, RegisterRequest } from '../api/auth.ts'
import { setUnauthorizedHandler } from '../api/client.ts'
import { AuthContext } from './useAuth.ts'
import type { AuthContextValue } from './useAuth.ts'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState(true)

  // Qualquer 401 da API significa que a sessão acabou.
  useEffect(() => setUnauthorizedHandler(() => setUser(null)), [])

  // O JS não consegue ler o cookie HttpOnly, então ao abrir o app
  // pergunta ao backend se o cookie ainda é válido.
  useEffect(() => {
    authApi
      .me()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  const login = useCallback(async (data: LoginRequest) => {
    setUser(await authApi.login(data))
  }, [])

  const register = useCallback(
    async (data: RegisterRequest) => {
      await authApi.register(data)
      // Cadastro não autentica, então já faz o login em seguida.
      await login({ username: data.username, password: data.password })
    },
    [login],
  )

  const logout = useCallback(async () => {
    try {
      await authApi.logout()
    } finally {
      setUser(null)
    }
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ user, loading, isAuthenticated: user !== null, login, register, logout }),
    [user, loading, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
