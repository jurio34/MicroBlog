import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError } from '../api/client.ts'
import { POST_MAX_LENGTH, postsApi } from '../api/posts.ts'
import type { Post } from '../api/posts.ts'

/** Janela para escrever um post, aberta pelo botão flutuante. */
export function Composer({ onClose, onCreated }: { onClose: () => void; onCreated: (post: Post) => void }) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const [content, setContent] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    dialogRef.current?.showModal()
  }, [])

  const remaining = POST_MAX_LENGTH - content.length
  const invalid = content.trim().length === 0 || remaining < 0

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (invalid) return
    setError(null)
    setLoading(true)
    try {
      onCreated(await postsApi.create(content.trim()))
      onClose()
    } catch (err) {
      setError(err instanceof ApiError ? (err.fields.content ?? err.message) : 'Erro inesperado.')
      setLoading(false)
    }
  }

  return (
    <dialog
      ref={dialogRef}
      className="composer"
      onClose={onClose}
      onClick={(e) => e.target === dialogRef.current && onClose()}
      aria-labelledby="composer-title"
    >
      <form onSubmit={handleSubmit}>
        <h2 id="composer-title">Novo post</h2>
        <textarea
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="O que está acontecendo?"
          rows={5}
          autoFocus
          aria-label="Conteúdo do post"
        />
        {error && <p className="form-error">{error}</p>}
        <div className="composer-footer">
          <span className={`counter${remaining < 0 ? ' counter--over' : remaining <= 20 ? ' counter--warn' : ''}`}>
            {remaining}
          </span>
          <button type="button" className="secondary" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" disabled={invalid || loading}>
            {loading ? 'Publicando…' : 'Publicar'}
          </button>
        </div>
      </form>
    </dialog>
  )
}
