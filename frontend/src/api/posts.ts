import { api } from './client.ts'

/** Espelha os records do backend (PostResponse, PagedResponse, LikeResponse). */
export interface Author {
  id: number
  username: string
}

export interface Post {
  id: number
  content: string
  /** LocalDateTime do Spring: sem fuso, ex. "2026-12-11T14:30:00". */
  createdAt: string
  author: Author
  likesCount: number
  likedByCurrentUser: boolean
}

export interface Paged<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface LikeResult {
  likesCount: number
  likedByCurrentUser: boolean
}

/** "following": posts de quem você segue + os seus. "all": todos os posts. */
export type FeedSource = 'following' | 'all'

export const POST_MAX_LENGTH = 280

export const postsApi = {
  list: (source: FeedSource, page = 0, size = 20) =>
    api<Paged<Post>>(`/posts${source === 'following' ? '/feed' : ''}?page=${page}&size=${size}`),
  create: (content: string) =>
    api<Post>('/posts', { method: 'POST', body: JSON.stringify({ content }) }),
  remove: (id: number) => api<void>(`/posts/${id}`, { method: 'DELETE' }),
  like: (id: number) => api<LikeResult>(`/posts/${id}/like`, { method: 'POST' }),
  unlike: (id: number) => api<LikeResult>(`/posts/${id}/like`, { method: 'DELETE' }),
}
