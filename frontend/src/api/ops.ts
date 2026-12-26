import { apiRequest } from '@/api/http'
import type { ApiMapping, ApiMappingInput } from '@/api/catalogue'

export type Scenario = {
  id: string
  name: string
  kind: string
  description: string | null
  httpStatus: number | null
  delayMs: number
  faultType: string | null
}

export type Specification = {
  id: string
  projectId: string
  projectName: string
  name: string
  versionLabel: string
  document: string
}

export type RequestLog = {
  id: string
  virtualServiceId: string | null
  virtualServiceName: string | null
  httpMethod: string
  requestUrl: string
  requestHeaders: string | null
  requestBody: string | null
  responseStatus: number | null
  responseBody: string | null
  durationMs: number | null
  occurredAt: string
}

export type Analytics = {
  requestVolume: number
  errorCount: number
  averageDurationMs: number
  statusDistribution: Record<string, number>
  engines: string[]
}

export type Team = { id: string; name: string }
export type UserAccount = { id: string; email: string; displayName: string; roleName: string }
export type AuditEvent = {
  id: string
  actorEmail: string | null
  action: string
  resourceType: string
  resourceId: string | null
  detail: string | null
  occurredAt: string
}

export function fetchScenarios() {
  return apiRequest<Scenario[]>('/api/v1/scenarios')
}

export function applyScenario(id: string, serviceId: string) {
  return apiRequest<ApiMapping[]>(`/api/v1/scenarios/${id}/apply`, {
    method: 'POST',
    body: JSON.stringify({ serviceId }),
  })
}

export function fetchSpecifications() {
  return apiRequest<Specification[]>('/api/v1/specifications')
}

export function createSpecification(input: {
  projectId: string
  name: string
  versionLabel: string
  document: string
}) {
  return apiRequest<Specification>('/api/v1/specifications', {
    method: 'POST',
    body: JSON.stringify(input),
  })
}

export function generateFromSpecification(id: string, serviceId: string) {
  return apiRequest<ApiMapping[]>(`/api/v1/specifications/${id}/generate`, {
    method: 'POST',
    body: JSON.stringify({ serviceId }),
  })
}

export function fetchRequests(serviceId?: string, q?: string) {
  const params = new URLSearchParams()
  if (serviceId) params.set('serviceId', serviceId)
  if (q) params.set('q', q)
  const suffix = params.size ? `?${params.toString()}` : ''
  return apiRequest<RequestLog[]>(`/api/v1/requests${suffix}`)
}

export function fetchAnalytics() {
  return apiRequest<Analytics>('/api/v1/analytics')
}

export function runTester(input: { method: string; url: string; body?: string }) {
  return apiRequest<{ status: number; body: string; durationMs: number }>('/api/v1/tester', {
    method: 'POST',
    body: JSON.stringify(input),
  })
}

export function generateAiMappings(document: string) {
  return apiRequest<ApiMappingInput[]>('/api/v1/ai/mappings', {
    method: 'POST',
    body: JSON.stringify({ document }),
  })
}

export function fetchTeams() {
  return apiRequest<Team[]>('/api/v1/teams')
}

export function createTeam(name: string) {
  return apiRequest<Team>('/api/v1/teams', { method: 'POST', body: JSON.stringify({ name }) })
}

export function fetchUsers() {
  return apiRequest<UserAccount[]>('/api/v1/users')
}

export function createUser(input: { email: string; displayName: string; password: string; roleName: string }) {
  return apiRequest<UserAccount>('/api/v1/users', { method: 'POST', body: JSON.stringify(input) })
}

export function fetchAudit() {
  return apiRequest<AuditEvent[]>('/api/v1/audit')
}

export function createEnvironment(input: { code: string; name: string }) {
  return apiRequest<{ id: string; code: string; name: string }>('/api/v1/environments', {
    method: 'POST',
    body: JSON.stringify(input),
  })
}

export function updateEnvironment(id: string, input: { code: string; name: string }) {
  return apiRequest<{ id: string; code: string; name: string }>(`/api/v1/environments/${id}`, {
    method: 'PUT',
    body: JSON.stringify(input),
  })
}

export function deleteEnvironment(id: string) {
  return apiRequest<void>(`/api/v1/environments/${id}`, { method: 'DELETE' })
}
