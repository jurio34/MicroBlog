import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { ApiError } from '../api/client.ts'
import { useAuth } from '../auth/useAuth.ts'
import { AuthLayout } from '../components/AuthLayout.tsx'

export function RegisterPage() {
  const { register, isAuthenticated, loading: checkingSession } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', email: '', password: '', confirm: '' })
  const [error, setError] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [loading, setLoading] = useState(false)

  if (checkingSession) return null
  if (isAuthenticated) return <Navigate to="/" replace />

  const set = (field: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((f) => ({ ...f, [field]: e.target.value }))

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setFieldErrors({})

    if (form.password !== form.confirm) {
      setFieldErrors({ confirm: 'As senhas não coincidem.' })
      return
    }

    setLoading(true)
    try {
      await register({ username: form.username, email: form.email, password: form.password })
      navigate('/', { replace: true })
    } catch (err) {
      if (err instanceof ApiError) {
        setFieldErrors(err.fields)
        setError(err.message)
      } else {
        setError('Erro inesperado.')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout title="Criar conta">
      <form onSubmit={handleSubmit} noValidate>
        <label>
          Username
          <input value={form.username} onChange={set('username')} autoComplete="username" autoFocus />
          {fieldErrors.username && <span className="field-error">{fieldErrors.username}</span>}
        </label>

        <label>
          Email
          <input type="email" value={form.email} onChange={set('email')} autoComplete="email" />
          {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
        </label>

        <label>
          Senha
          <input type="password" value={form.password} onChange={set('password')} autoComplete="new-password" />
          {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
        </label>

        <label>
          Confirmar senha
          <input type="password" value={form.confirm} onChange={set('confirm')} autoComplete="new-password" />
          {fieldErrors.confirm && <span className="field-error">{fieldErrors.confirm}</span>}
        </label>

        {error && <p className="form-error">{error}</p>}

        <button type="submit" disabled={loading}>
          {loading ? 'Criando…' : 'Criar conta'}
        </button>
      </form>

      <p className="switch">
        Já tem conta? <Link to="/login">Entrar</Link>
      </p>
    </AuthLayout>
  )
}
