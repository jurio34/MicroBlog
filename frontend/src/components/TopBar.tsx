import type { ReactNode } from 'react'

/** Barra superior no estilo do Blogger, usada no login e no painel. */
export function TopBar({ children }: { children?: ReactNode }) {
  return (
    <header className="topbar">
      <div className="topbar-brand">
        <span className="logo-mark" aria-hidden="true">M</span>
        <span className="brand">MicroblogX</span>
      </div>
      {children && <div className="topbar-actions">{children}</div>}
    </header>
  )
}

export function Avatar({ name, size = 'md' }: { name: string; size?: 'sm' | 'md' | 'lg' }) {
  return (
    <span className={`avatar avatar--${size}`} aria-hidden="true">
      {name.charAt(0).toUpperCase()}
    </span>
  )
}
