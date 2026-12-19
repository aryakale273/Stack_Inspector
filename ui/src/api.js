// Thin wrapper around the backend API. See README for the full contract.
// Stack values are strings everywhere: Number() would round anything beyond 2^53.

const BASE = '/api/stack';
const TIMEOUT_MS = 10_000;

async function request(path, options = {}) {
  let res;
  let body;
  try {
    res = await fetch(BASE + path, {
      cache: 'no-store',
      signal: AbortSignal.timeout(TIMEOUT_MS),
      ...options,
    });
    body = await res.json();
  } catch {
    // No connection, a timeout, or a reply that is not JSON (Vite's proxy sends an empty 500).
    throw new Error('Could not reach the server.');
  }
  if (!res.ok) {
    throw new Error(body?.message || `Request failed (HTTP ${res.status})`);
  }
  return body;
}

export function getState() {
  return request('');
}

export function push(value) {
  return request('/push', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ value }),
  });
}

export function pop() {
  return request('/pop', { method: 'POST' });
}

export function clear() {
  return request('', { method: 'DELETE' });
}
