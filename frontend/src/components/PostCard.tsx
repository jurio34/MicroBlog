import { useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError } from '../api/client.ts'
import { postsApi } from '../api/posts.ts'
import type { Post } from '../api/posts.ts'
import { Avatar } from './TopBar.tsx'

const dateFormat = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short', year: 'numeric' })
const timeFormat = new Intl.DateTimeFormat('pt-BR', { hour: '2-digit', minute: '2-digit' })

/** O backend manda LocalDateTime sem fuso; o Date interpreta como horário local. */
function formatDate(iso: string) {
  const date = new Date(iso)
  const isToday = date.toDateString() === new Date().toDateString()
  return isToday ? `Hoje, ${timeFormat.format(date)}` : dateFormat.format(date)
}

interface Props {
  post: Post
  isOwn: boolean
  onChange: (post: Post) => void
  onDelete: (id: number) => void
}

export function PostCard({ post, isOwn, onChange, onDelete }: Props) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function toggleLike() {
    setBusy(true)
    setError(null)
    try {
      const result = post.likedByCurrentUser ? await postsApi.unlike(post.id) : await postsApi.like(post.id)
      onChange({ ...post, ...result })
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível curtir.')
    } finally {
      setBusy(false)
    }
  }

  async function remove() {
    if (!window.confirm('Apagar este post? Essa ação não pode ser desfeita.')) return
    setBusy(true)
    setError(null)
    try {
      await postsApi.remove(post.id)
      onDelete(post.id)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível apagar.')
      setBusy(false)
    }
  }

  return (
    <article className="post-card">
      <Avatar name={post.author.username} />

      <div className="post-body">
        <header className="post-meta">
          <Link to={`/u/${encodeURIComponent(post.author.username)}`} className="post-author">
            @{post.author.username}
          </Link>
          {isOwn && <span className="chip">você</span>}
          <span className="post-date">
            <span className="post-status">Publicado</span> · <time dateTime={post.createdAt}>{formatDate(post.createdAt)}</time>
          </span>
        </header>

        <p className="post-content">{post.content}</p>

        {error && <p className="field-error">{error}</p>}
      </div>

      <div className="post-actions">
        <button
          type="button"
          className={`icon-btn${post.likedByCurrentUser ? ' is-active' : ''}`}
          onClick={toggleLike}
          disabled={busy}
          aria-pressed={post.likedByCurrentUser}
          aria-label={post.likedByCurrentUser ? 'Descurtir' : 'Curtir'}
        >
          <span aria-hidden="true">{post.likedByCurrentUser ? '♥' : '♡'}</span>
          {post.likesCount}
        </button>
        {isOwn && (
          <button type="button" className="icon-btn icon-btn--danger" onClick={remove} disabled={busy} aria-label="Apagar post">
            <span aria-hidden="true">🗑</span>
          </button>
        )}
      </div>
    </article>
  )
}
