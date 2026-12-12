import { Navigate } from 'react-router-dom'
import type { ReactNode } from 'react'
import { useAuth } from '../auth/useAuth.ts'

export function ProtectedRoute({ children }: { children: ReactNode }) {
  const { isAuthenticated, loading } = useAuth()
  if (loading) return <p className="loading">Carregando…</p>
  return isAuthenticated ? children : <Navigate to="/login" replace />
}
