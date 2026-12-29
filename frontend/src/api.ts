export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  const token = sessionStorage.getItem('jwt')

  if (options.body) {
    headers.set('Content-Type', 'application/json')
  }

  if (token && !path.startsWith('/public') && !path.startsWith('/auth')) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(`/api${path}`, { ...options, headers })

  if (response.status === 401 && headers.has('Authorization')) {
    sessionStorage.removeItem('jwt')
    window.location.assign('/login')
  }

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    const fields = data?.errors ? Object.entries(data.errors).map(([key, value]) => `${key}: ${value}`) : []
    throw new Error(fields.join(', ') || data?.detail || data?.message || `Error ${response.status}`)
  }

  return data as T
}