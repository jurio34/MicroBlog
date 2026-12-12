import { useState } from 'react'
import type { ReactNode } from 'react'
import { NavLink } from 'react-router-dom'
import type { Post } from '../api/posts.ts'
import { useAuth } from '../auth/useAuth.ts'
import { Composer } from './Composer.tsx'
import { Avatar, TopBar } from './TopBar.tsx'

/** Casca do painel: barra superior, menu lateral e botão flutuante de novo post. */
export function DashboardLayout({
  children,
  onPostCreated,
}: {
  children: ReactNode
  onPostCreated?: (post: Post) => void
}) {
  const { user, logout } = useAuth()
  const [composing, setComposing] = useState(false)

  return (
    <div className="dashboard">
      <TopBar>
        {user && (
          <>
            <NavLink to={`/u/${encodeURIComponent(user.username)}`} className="topbar-user">
              <Avatar name={user.username} size="sm" />
              {user.username}
            </NavLink>
            <button className="secondary" onClick={logout}>
              Sair
            </button>
          </>
        )}
      </TopBar>

      <div className="dashboard-body">
        <nav className="sidebar" aria-label="Navegação principal">
          <NavLink to="/" end className="sidebar-link">
            <span aria-hidden="true">▤</span> Seguindo
          </NavLink>
          <NavLink to="/explorar" className="sidebar-link">
            <span aria-hidden="true">◎</span> Explorar
          </NavLink>
          {user && (
            <NavLink to={`/u/${encodeURIComponent(user.username)}`} className="sidebar-link">
              <span aria-hidden="true">☺</span> Meu perfil
            </NavLink>
          )}
        </nav>

        <main className="feed">{children}</main>
      </div>

      <button type="button" className="fab" onClick={() => setComposing(true)} aria-label="Novo post">
        +
      </button>

      {composing && (
        <Composer onClose={() => setComposing(false)} onCreated={(post) => onPostCreated?.(post)} />
      )}
    </div>
  )
}
