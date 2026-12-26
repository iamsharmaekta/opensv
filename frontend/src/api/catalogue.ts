import { apiRequest } from '@/api/http'

export type ServiceStatus = 'STOPPED' | 'RUNNING'
export type HttpMethodName = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE' | 'HEAD' | 'OPTIONS'

export type CatalogueSummary = {
  projects: number
  virtualServices: number
  activeVirtualServices: number
  apiMappings: number
}

export type Project = {
  id: string
  name: string
  description: string | null
  ownerName: string
  teamName: string | null
  createdAt: string
  updatedAt: string
}

export type ProjectInput = {
  name: string
  description?: string
}

export type Environment = {
  id: string
  code: string
  name: string
}

export type EngineInstance = {
  id: string
  name: string
  engineKey: string
  baseUrl: string
  status: string
}

export type VirtualService = {
  id: string
  projectId: string
  projectName: string
  environmentId: string
  environmentCode: string
  engineInstanceId: string
  engineInstanceName: string
  name: string
  basePath: string
  status: ServiceStatus
  createdAt: string
  updatedAt: string
}

export type VirtualServiceInput = {
  name: string
  basePath: string
  projectId: string
  environmentId?: string
  engineInstanceId?: string
}

export type ApiMapping = {
  id: string
  virtualServiceId: string
  virtualServiceName: string
  projectId: string
  httpMethod: HttpMethodName
  urlPattern: string
  queryParameters: string | null
  requestHeaders: string | null
  bodyPattern: string | null
  responseStatus: number
  responseHeaders: string | null
  responseBody: string | null
  fixedDelayMs: number
  priority: number
  faultType: string | null
  templatingEnabled: boolean
  createdAt: string
  updatedAt: string
}

export type ApiMappingInput = {
  httpMethod: HttpMethodName
  urlPattern: string
  queryParameters?: string
  requestHeaders?: string
  bodyPattern?: string
  responseStatus: number
  responseHeaders?: string
  responseBody?: string
  fixedDelayMs: number
  priority: number
  faultType?: string
  templatingEnabled?: boolean
}

export function fetchSummary() {
  return apiRequest<CatalogueSummary>('/api/v1/platform/summary')
}

export function fetchProjects(query?: string) {
  const params = query ? `?q=${encodeURIComponent(query)}` : ''
  return apiRequest<Project[]>(`/api/v1/projects${params}`)
}

export function createProject(input: ProjectInput) {
  return apiRequest<Project>('/api/v1/projects', { method: 'POST', body: JSON.stringify(input) })
}

export function updateProject(id: string, input: ProjectInput) {
  return apiRequest<Project>(`/api/v1/projects/${id}`, { method: 'PUT', body: JSON.stringify(input) })
}

export function deleteProject(id: string) {
  return apiRequest<void>(`/api/v1/projects/${id}`, { method: 'DELETE' })
}

export function fetchEnvironments() {
  return apiRequest<Environment[]>('/api/v1/environments')
}

export function fetchEngineInstances() {
  return apiRequest<EngineInstance[]>('/api/v1/engine-instances')
}

export function fetchService(id: string) {
  return apiRequest<VirtualService>(`/api/v1/services/${id}`)
}

export function fetchServices(projectId?: string) {
  const params = projectId ? `?projectId=${encodeURIComponent(projectId)}` : ''
  return apiRequest<VirtualService[]>(`/api/v1/services${params}`)
}

export function createService(input: VirtualServiceInput) {
  return apiRequest<VirtualService>('/api/v1/services', { method: 'POST', body: JSON.stringify(input) })
}

export function updateService(id: string, input: VirtualServiceInput) {
  return apiRequest<VirtualService>(`/api/v1/services/${id}`, { method: 'PUT', body: JSON.stringify(input) })
}

export function deleteService(id: string) {
  return apiRequest<void>(`/api/v1/services/${id}`, { method: 'DELETE' })
}

export function startService(id: string) {
  return apiRequest<VirtualService>(`/api/v1/services/${id}/start`, { method: 'POST' })
}

export function stopService(id: string) {
  return apiRequest<VirtualService>(`/api/v1/services/${id}/stop`, { method: 'POST' })
}

export function fetchMappings(serviceId?: string) {
  const params = serviceId ? `?serviceId=${encodeURIComponent(serviceId)}` : ''
  return apiRequest<ApiMapping[]>(`/api/v1/mappings${params}`)
}

export function createMapping(serviceId: string, input: ApiMappingInput) {
  return apiRequest<ApiMapping>(`/api/v1/services/${serviceId}/mappings`, {
    method: 'POST',
    body: JSON.stringify(input),
  })
}

export function updateMapping(id: string, input: ApiMappingInput) {
  return apiRequest<ApiMapping>(`/api/v1/mappings/${id}`, { method: 'PUT', body: JSON.stringify(input) })
}

export function deleteMapping(id: string) {
  return apiRequest<void>(`/api/v1/mappings/${id}`, { method: 'DELETE' })
}

export function exportMappings(serviceId: string) {
  return apiRequest<ApiMapping[]>(`/api/v1/services/${serviceId}/mappings/export`)
}

export function importMappings(serviceId: string, mappings: ApiMappingInput[]) {
  return apiRequest<ApiMapping[]>(`/api/v1/services/${serviceId}/mappings/import`, {
    method: 'POST',
    body: JSON.stringify({ mappings }),
  })
}
