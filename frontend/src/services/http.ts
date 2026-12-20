const base = (import.meta.env.VITE_API_BASE || '/api/v1').replace(/\/$/, '')
export async function request<T>(
  path: string,
  method = 'GET',
  body?: unknown,
  signal?: AbortSignal,
): Promise<T> {
  let response: Response
  try {
    response = await fetch(base + path, {
      method,
      signal,
      cache: 'no-store',
      headers:
        body === undefined
          ? { Accept: 'application/json' }
          : { Accept: 'application/json', 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch (e) {
    if (e instanceof DOMException && e.name === 'AbortError') throw e
    throw new Error('Не вдалося підключитися до backend. Перевірте, чи він запущений.')
  }
  const raw = await response.text()
  let data: unknown = null
  try {
    data = raw ? JSON.parse(raw) : null
  } catch {
    data = raw
  }
  if (!response.ok) {
    const error = data && typeof data === 'object' ? (data as Record<string, unknown>) : {}
    const message =
      error.message ||
      error.detail ||
      error.error ||
      (typeof data === 'string' && !data.startsWith('<') ? data : null)
    throw new Error(`${response.status} — ${message || 'Помилка запиту'}`)
  }
  if (raw && typeof data === 'string')
    throw new Error('Сервер повернув не JSON. Перевірте VITE_API_BASE та адресу backend.')
  return data as T
}
