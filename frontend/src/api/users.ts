import { api } from './client.ts'
import type { Paged, Post } from './posts.ts'

/** Espelha ProfileResponse e FollowResponse do backend. */
export interface Profile {
  id: number
  username: string
  followersCount: number
  followingCount: number
  postsCount: number
  followedByCurrentUser: boolean
}

export interface FollowResult {
  followersCount: number
  followedByCurrentUser: boolean
}

const path = (username: string) => `/users/${encodeURIComponent(username)}`

export const usersApi = {
  profile: (username: string) => api<Profile>(path(username)),
  posts: (username: string, page = 0, size = 20) =>
    api<Paged<Post>>(`${path(username)}/posts?page=${page}&size=${size}`),
  follow: (username: string) => api<FollowResult>(`${path(username)}/follow`, { method: 'POST' }),
  unfollow: (username: string) => api<FollowResult>(`${path(username)}/follow`, { method: 'DELETE' }),
}
