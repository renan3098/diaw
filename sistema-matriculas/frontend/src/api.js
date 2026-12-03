// Chamadas à API. O Vite redireciona /api para o back-end (localhost:8080).
async function request(method, path, body) {
  const res = await fetch(`/api${path}`, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  })
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    if (res.status === 401) throw new Error(data?.erro || 'Faça login para continuar.')
    if (res.status === 403) throw new Error(data?.erro || 'Acesso negado.')
    throw new Error(data?.erro || `Erro ${res.status}`)
  }
  return data
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body),
  put: (path, body) => request('PUT', path, body),
  del: (path) => request('DELETE', path),
}
