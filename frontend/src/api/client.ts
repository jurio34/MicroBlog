/** Espelha o record ApiError do backend. */
export interface ApiErrorBody {
  timestamp?: string
  status: number
  error?: string
  message: string
  path?: string
  fields?: { field: string; message: string }[]
}

export class ApiError extends Error {
  readonly status: number
  readonly fields: Record<string, string>

  constructor(body: ApiErrorBody) {
    super(body.message)
    this.status = body.status
    this.fields = Object.fromEntries((body.fields ?? []).map((f) => [f.field, f.message]))
  }
}

/** Chamado quando a API responde 401 (sessão expirada/inválida). */
let onUnauthorized: () => void = () => {}
export function setUnauthorizedHandler(fn: () => void) {
  onUnauthorized = fn
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  let res: Response
  try {
    // O JWT vai num cookie HttpOnly: o navegador anexa sozinho e o JS nunca o vê.
    // 'include' garante o envio mesmo se o frontend for servido de outra origem no futuro.
    res = await fetch(`/api${path}`, { ...options, headers, credentials: 'include' })
  } catch {
    throw new ApiError({ status: 0, message: 'Não foi possível conectar ao servidor.' })
  }

  if (res.status === 401) onUnauthorized()

  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new ApiError(body ?? { status: res.status, message: `Erro ${res.status}` })
  }

  if (res.status === 204) return undefined as T
  return res.json() as Promise<T>
}
