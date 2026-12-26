import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'

import {
  createMapping,
  createProject,
  createService,
  deleteMapping,
  deleteProject,
  deleteService,
  exportMappings,
  fetchEngineInstances,
  fetchEnvironments,
  fetchMappings,
  fetchProjects,
  fetchServices,
  fetchSummary,
  importMappings,
  startService,
  stopService,
  updateMapping,
  updateProject,
  updateService,
  type ApiMappingInput,
  type ProjectInput,
  type VirtualServiceInput,
} from '@/api/catalogue'

export function useSummary() {
  return useQuery({ queryKey: ['catalogue-summary'], queryFn: fetchSummary })
}

export function useProjects(query?: string) {
  return useQuery({ queryKey: ['projects', query ?? ''], queryFn: () => fetchProjects(query) })
}

export function useEnvironments() {
  return useQuery({ queryKey: ['environments'], queryFn: fetchEnvironments })
}

export function useEngineInstances() {
  return useQuery({ queryKey: ['engine-instances'], queryFn: fetchEngineInstances })
}

export function useServices(projectId?: string) {
  return useQuery({ queryKey: ['services', projectId ?? ''], queryFn: () => fetchServices(projectId) })
}

export function useMappings(serviceId?: string) {
  return useQuery({ queryKey: ['mappings', serviceId ?? ''], queryFn: () => fetchMappings(serviceId) })
}

function useInvalidateCatalogue() {
  const queryClient = useQueryClient()
  return () =>
    Promise.all([
      queryClient.invalidateQueries({ queryKey: ['catalogue-summary'] }),
      queryClient.invalidateQueries({ queryKey: ['projects'] }),
      queryClient.invalidateQueries({ queryKey: ['services'] }),
      queryClient.invalidateQueries({ queryKey: ['mappings'] }),
    ])
}

export function useProjectMutations() {
  const invalidate = useInvalidateCatalogue()
  return {
    create: useMutation({ mutationFn: (input: ProjectInput) => createProject(input), onSuccess: invalidate }),
    update: useMutation({
      mutationFn: ({ id, input }: { id: string; input: ProjectInput }) => updateProject(id, input),
      onSuccess: invalidate,
    }),
    remove: useMutation({ mutationFn: (id: string) => deleteProject(id), onSuccess: invalidate }),
  }
}

export function useServiceMutations() {
  const invalidate = useInvalidateCatalogue()
  return {
    create: useMutation({ mutationFn: (input: VirtualServiceInput) => createService(input), onSuccess: invalidate }),
    update: useMutation({
      mutationFn: ({ id, input }: { id: string; input: VirtualServiceInput }) => updateService(id, input),
      onSuccess: invalidate,
    }),
    remove: useMutation({ mutationFn: (id: string) => deleteService(id), onSuccess: invalidate }),
    start: useMutation({ mutationFn: (id: string) => startService(id), onSuccess: invalidate }),
    stop: useMutation({ mutationFn: (id: string) => stopService(id), onSuccess: invalidate }),
  }
}

export function useMappingMutations() {
  const invalidate = useInvalidateCatalogue()
  return {
    create: useMutation({
      mutationFn: ({ serviceId, input }: { serviceId: string; input: ApiMappingInput }) =>
        createMapping(serviceId, input),
      onSuccess: invalidate,
    }),
    update: useMutation({
      mutationFn: ({ id, input }: { id: string; input: ApiMappingInput }) => updateMapping(id, input),
      onSuccess: invalidate,
    }),
    remove: useMutation({ mutationFn: (id: string) => deleteMapping(id), onSuccess: invalidate }),
    importMappings: useMutation({
      mutationFn: ({ serviceId, mappings }: { serviceId: string; mappings: ApiMappingInput[] }) =>
        importMappings(serviceId, mappings),
      onSuccess: invalidate,
    }),
    exportMappings: useMutation({ mutationFn: (serviceId: string) => exportMappings(serviceId) }),
  }
}
