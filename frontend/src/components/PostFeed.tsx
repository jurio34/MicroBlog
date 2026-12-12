import type { ReactNode } from 'react'
import { useAuth } from '../auth/useAuth.ts'
import type { PagedPosts } from '../hooks/usePagedPosts.ts'
import { PostCard } from './PostCard.tsx'

/** Lista de posts com estados de carregando, erro, vazio e "carregar mais". */
export function PostFeed({ feed, empty }: { feed: PagedPosts; empty: ReactNode }) {
  const { user } = useAuth()

  return (
    <>
      {feed.error && (
        <div className="form-error feed-error">
          {feed.error}{' '}
          <button type="button" className="link-btn" onClick={feed.retry}>
            Tentar de novo
          </button>
        </div>
      )}

      {!feed.loading && !feed.error && feed.posts.length === 0 && <div className="empty-state">{empty}</div>}

      <div className="post-list">
        {feed.posts.map((post) => (
          <PostCard
            key={post.id}
            post={post}
            isOwn={post.author.id === user?.id}
            onChange={feed.update}
            onDelete={feed.remove}
          />
        ))}
      </div>

      {feed.loading && <p className="loading">Carregando…</p>}

      {!feed.loading && feed.hasMore && (
        <button type="button" className="secondary load-more" onClick={feed.loadMore}>
          Carregar mais
        </button>
      )}
    </>
  )
}
