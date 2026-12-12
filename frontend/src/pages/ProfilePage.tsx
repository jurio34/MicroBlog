import { useCallback, useEffect, useState } from 'react'
import { NavLink, useParams } from 'react-router-dom'
import { ApiError } from '../api/client.ts'
import type { Post } from '../api/posts.ts'
import { usersApi } from '../api/users.ts'
import type { Profile } from '../api/users.ts'
import { useAuth } from '../auth/useAuth.ts'
import { DashboardLayout } from '../components/DashboardLayout.tsx'
import { FollowButton } from '../components/FollowButton.tsx'
import { PostFeed } from '../components/PostFeed.tsx'
import { Avatar } from '../components/TopBar.tsx'
import { usePagedPosts } from '../hooks/usePagedPosts.ts'

/** Rota /u/:username. O key força um estado novo ao trocar de perfil. */
export function ProfileRoute() {
  const { username = '' } = useParams()
  return <ProfilePage key={username} username={username} />
}

function ProfilePage({ username }: { username: string }) {
  const { user } = useAuth()
  const [profile, setProfile] = useState<Profile | null>(null)
  const [error, setError] = useState<string | null>(null)

  const fetcher = useCallback((page: number) => usersApi.posts(username, page), [username])
  const feed = usePagedPosts(fetcher)

  useEffect(() => {
    usersApi
      .profile(username)
      .then(setProfile)
      .catch((err) => setError(err instanceof ApiError ? err.message : 'Não foi possível carregar o perfil.'))
  }, [username])

  const isMe = profile !== null && profile.id === user?.id

  // Post novo só aparece aqui se for o meu próprio perfil.
  const handleCreated = (post: Post) => {
    if (isMe) feed.prepend(post)
  }

  if (error) {
    return (
      <DashboardLayout>
        <div className="empty-state">
          <p>{error}</p>
          <p className="muted">
            Voltar para <NavLink to="/explorar">Explorar</NavLink>.
          </p>
        </div>
      </DashboardLayout>
    )
  }

  return (
    <DashboardLayout onPostCreated={handleCreated}>
      {!profile ? (
        <p className="loading">Carregando…</p>
      ) : (
        <>
          <section className="profile-card">
            <Avatar name={profile.username} size="lg" />
            <div className="profile-info">
              <h1>@{profile.username}</h1>
              <ul className="profile-stats">
                <li>
                  <strong>{feed.loading ? profile.postsCount : feed.total}</strong> posts
                </li>
                <li>
                  <strong>{profile.followersCount}</strong> {profile.followersCount === 1 ? 'seguidor' : 'seguidores'}
                </li>
                <li>
                  <strong>{profile.followingCount}</strong> seguindo
                </li>
              </ul>
            </div>
            {isMe ? (
              <span className="chip">você</span>
            ) : (
              <FollowButton
                username={profile.username}
                following={profile.followedByCurrentUser}
                onChange={(r) => setProfile({ ...profile, ...r })}
              />
            )}
          </section>

          <div className="feed-header">
            <h2>Posts</h2>
          </div>

          <PostFeed
            feed={feed}
            empty={<p>{isMe ? 'Você ainda não publicou nada. Use o botão +.' : `@${profile.username} ainda não publicou nada.`}</p>}
          />
        </>
      )}
    </DashboardLayout>
  )
}
