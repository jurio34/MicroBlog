import { useCallback, useEffect, useState } from 'react'
import { ApiError } from '../api/client.ts'
import type { Paged, Post } from '../api/posts.ts'

/**
 * Lista paginada de posts (feed, explorar, perfil).
 * `fetcher` deve ser estável (useCallback); quando muda, a lista recarrega do zero.
 */
export function usePagedPosts(fetcher: (page: number) => Promise<Paged<Post>>) {
  const [posts, setPosts] = useState<Post[]>([])
  const [page, setPage] = useState(0)
  const [last, setLast] = useState(true)
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  // Não mexe em loading/error antes do fetch: o estado inicial já é "carregando",
  // e quem pede mais páginas (load) faz isso no próprio clique.
  const fetchPage = useCallback(
    async (pageToLoad: number) => {
      try {
        const res = await fetcher(pageToLoad)
        setPosts((prev) => (pageToLoad === 0 ? res.content : [...prev, ...res.content]))
        setPage(res.page)
        setLast(res.last)
        setTotal(res.totalElements)
      } catch (err) {
        setError(err instanceof ApiError ? err.message : 'Não foi possível carregar os posts.')
      } finally {
        setLoading(false)
      }
    },
    [fetcher],
  )

  useEffect(() => {
    // Os setState de fetchPage só rodam depois do await (falso positivo do linter).
    // oxlint-disable-next-line react/set-state-in-effect
    fetchPage(0)
  }, [fetchPage])

  const load = (pageToLoad: number) => {
    setLoading(true)
    setError(null)
    fetchPage(pageToLoad)
  }

  return {
    posts,
    total,
    loading,
    error,
    hasMore: !last,
    loadMore: () => load(page + 1),
    retry: () => load(posts.length === 0 ? 0 : page + 1),
    update: (updated: Post) => setPosts((prev) => prev.map((p) => (p.id === updated.id ? updated : p))),
    remove: (id: number) => {
      setPosts((prev) => prev.filter((p) => p.id !== id))
      setTotal((t) => t - 1)
    },
    prepend: (post: Post) => {
      setPosts((prev) => [post, ...prev])
      setTotal((t) => t + 1)
    },
  }
}

export type PagedPosts = ReturnType<typeof usePagedPosts>
