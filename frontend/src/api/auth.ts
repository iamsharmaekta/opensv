import { apiRequest } from '@/api/http'

export type SessionUser = {
  id: string
  email: string
  displayName: string
  roleName: string
}

export function login(email: string, password: string) {
  return apiRequest<SessionUser>('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  })
}

export function logout() {
  return apiRequest<void>('/api/v1/auth/logout', { method: 'POST' })
}

export function fetchMe() {
  return apiRequest<SessionUser>('/api/v1/auth/me')
}
