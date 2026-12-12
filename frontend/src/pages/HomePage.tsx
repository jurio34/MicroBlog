import { useCallback } from 'react'
import { NavLink } from 'react-router-dom'
import { postsApi } from '../api/posts.ts'
import type { FeedSource } from '../api/posts.ts'
import { DashboardLayout } from '../components/DashboardLayout.tsx'
import { PostFeed } from '../components/PostFeed.tsx'
import { usePagedPosts } from '../hooks/usePagedPosts.ts'

const TITLES: Record<FeedSource, string> = { following: 'Seguindo', all: 'Explorar' }

/** Painel principal: lista de posts no estilo do dashboard do Blogger. */
export function HomePage({ source }: { source: FeedSource }) {
  const fetcher = useCallback((page: number) => postsApi.list(source, page), [source])
  const feed = usePagedPosts(fetcher)

  return (
    <DashboardLayout onPostCreated={feed.prepend}>
      <div className="feed-header">
        <h1>
          {TITLES[source]} <span className="feed-count">({feed.total})</span>
        </h1>
      </div>

      <PostFeed
        feed={feed}
        empty={
          source === 'following' ? (
            <>
              <p>Seu feed está vazio.</p>
              <p className="muted">
                Publique algo pelo botão <strong>+</strong> ou descubra pessoas para seguir em{' '}
                <NavLink to="/explorar">Explorar</NavLink>.
              </p>
            </>
          ) : (
            <p>Ninguém postou nada ainda. Que tal ser o primeiro?</p>
          )
        }
      />
    </DashboardLayout>
  )
}
