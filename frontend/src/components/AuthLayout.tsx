import type { ReactNode } from 'react'
import { TopBar } from './TopBar.tsx'

export function AuthLayout({
  title,
  subtitle = 'para continuar no MicroblogX',
  children,
}: {
  title: string
  subtitle?: string
  children: ReactNode
}) {
  return (
    <div className="auth-page">
      <TopBar />

      <main className="auth-main">
        <div className="auth-card">
          <span className="logo-mark logo-mark--lg" aria-hidden="true">M</span>
          <h1>{title}</h1>
          <p className="auth-subtitle">{subtitle}</p>
          {children}
        </div>

        <footer className="auth-footer">
          <span>Termos de Serviço</span>
          <span aria-hidden="true">·</span>
          <span>Privacidade</span>
          <span aria-hidden="true">·</span>
          <span>Política de Conteúdo</span>
        </footer>
      </main>
    </div>
  )
}
