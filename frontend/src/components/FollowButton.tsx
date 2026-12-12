import { useState } from 'react'
import { ApiError } from '../api/client.ts'
import { usersApi } from '../api/users.ts'
import type { FollowResult } from '../api/users.ts'

interface Props {
  username: string
  following: boolean
  onChange: (result: FollowResult) => void
}

/**
 * "Seguir" (botão cheio, em degradê) ou "Seguindo" (contorno), que vira
 * "Deixar de seguir" ao passar o mouse.
 */
export function FollowButton({ username, following, onChange }: Props) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function toggle() {
    setBusy(true)
    setError(null)
    try {
      onChange(following ? await usersApi.unfollow(username) : await usersApi.follow(username))
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível atualizar.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="follow">
      <button
        type="button"
        className={following ? 'follow-btn follow-btn--following' : 'follow-btn'}
        onClick={toggle}
        disabled={busy}
        aria-pressed={following}
      >
        {following ? (
          <>
            <span className="follow-label">Seguindo</span>
            <span className="follow-label--hover">Deixar de seguir</span>
          </>
        ) : (
          'Seguir'
        )}
      </button>
      {error && <span className="field-error">{error}</span>}
    </div>
  )
}
