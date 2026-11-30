const AUTH = import.meta.env.VITE_API_AUTH_URL ?? 'http://localhost:8082';
const PRODUCTOS = import.meta.env.VITE_API_PRODUCTOS_URL ?? 'http://localhost:8081';

export async function apiAuth(path, { method = 'GET', body, token } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(`${AUTH}${path}`, {
    method, headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.error || data.message || `HTTP ${res.status}`);
  }
  return res.status === 204 ? null : res.json();
}

export async function apiProductos(path, { method = 'GET', body } = {}) {
  const res = await fetch(`${PRODUCTOS}${path}`, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.error || data.message || `HTTP ${res.status}`);
  }

  return res.status === 204 ? null : res.json();
}
