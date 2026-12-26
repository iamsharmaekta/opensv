import { useMemo, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router'

import type { VirtualService } from '@/api/catalogue'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select } from '@/components/ui/field'
import { useEngineInstances, useEnvironments, useProjects, useServiceMutations, useServices } from '@/hooks/useCatalogue'
import { cn } from '@/lib/utils'

export function ServicesPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const projectId = searchParams.get('projectId') ?? ''
  const [editing, setEditing] = useState<VirtualService | null>(null)
  const [name, setName] = useState('')
  const [basePath, setBasePath] = useState('')
  const [formProjectId, setFormProjectId] = useState('')
  const [environmentId, setEnvironmentId] = useState('')
  const [engineInstanceId, setEngineInstanceId] = useState('')
  const [formError, setFormError] = useState<string | null>(null)

  const projects = useProjects()
  const environments = useEnvironments()
  const engines = useEngineInstances()
  const services = useServices(projectId || undefined)
  const mutations = useServiceMutations()

  const defaultProjectId = useMemo(() => projectId || projects.data?.[0]?.id || '', [projectId, projects.data])
  const selectedProjectId = formProjectId || defaultProjectId

  function startCreate() {
    setEditing(null)
    setName('')
    setBasePath('')
    setFormProjectId(defaultProjectId)
    setEnvironmentId(environments.data?.find((item) => item.code === 'DEV')?.id ?? '')
    setEngineInstanceId(engines.data?.[0]?.id ?? '')
    setFormError(null)
  }

  function startEdit(service: VirtualService) {
    setEditing(service)
    setName(service.name)
    setBasePath(service.basePath)
    setFormProjectId(service.projectId)
    setEnvironmentId(service.environmentId)
    setEngineInstanceId(service.engineInstanceId)
    setFormError(null)
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    const input = {
      name,
      basePath,
      projectId: selectedProjectId,
      environmentId: environmentId || undefined,
      engineInstanceId: engineInstanceId || undefined,
    }
    try {
      if (editing) {
        await mutations.update.mutateAsync({ id: editing.id, input })
      } else {
        await mutations.create.mutateAsync(input)
      }
      startCreate()
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not save the virtual service')
    }
  }

  async function onDelete(service: VirtualService) {
    if (!window.confirm(`Delete virtual service “${service.name}” and its mappings?`)) {
      return
    }
    try {
      await mutations.remove.mutateAsync(service.id)
      if (editing?.id === service.id) {
        startCreate()
      }
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not delete the virtual service')
    }
  }

  async function onToggle(service: VirtualService) {
    setFormError(null)
    try {
      if (service.status === 'RUNNING') {
        await mutations.stop.mutateAsync(service.id)
      } else {
        await mutations.start.mutateAsync(service.id)
      }
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not change service status')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Virtual services</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Start deploys mappings to the assigned engine. Stop unloads those stubs.
          </p>
        </div>
        <Button variant="outline" onClick={startCreate}>
          New service
        </Button>
      </div>

      <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_20rem]">
        <div className="space-y-3">
          <Label htmlFor="service-project-filter">Filter by project</Label>
          <Select
            id="service-project-filter"
            value={projectId}
            onChange={(event) => {
              const next = event.target.value
              setSearchParams(next ? { projectId: next } : {})
            }}
          >
            <option value="">All projects</option>
            {projects.data?.map((project) => (
              <option key={project.id} value={project.id}>
                {project.name}
              </option>
            ))}
          </Select>

          {services.isLoading ? <LoadingState label="Loading virtual services…" /> : null}
          {services.error ? (
            <ErrorState
              title="Virtual services unavailable"
              message={services.error instanceof Error ? services.error.message : 'Could not load virtual services'}
              onRetry={() => services.refetch()}
            />
          ) : null}
          {services.data?.length === 0 ? (
            <EmptyState title="No virtual services" message="Create a service, then add API mappings." />
          ) : null}

          {services.data && services.data.length > 0 ? (
            <div className="overflow-x-auto rounded-md border border-border">
              <table className="min-w-full text-left text-sm">
                <thead className="bg-muted text-muted-foreground">
                  <tr>
                    <th className="px-3 py-2 font-medium">Service</th>
                    <th className="px-3 py-2 font-medium">Environment</th>
                    <th className="px-3 py-2 font-medium">Status</th>
                    <th className="px-3 py-2 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {services.data.map((service) => (
                    <tr key={service.id} className="border-t border-border">
                      <td className="px-3 py-2">
                        <p className="font-medium">{service.name}</p>
                        <p className="text-muted-foreground">
                          {service.projectName} · {service.basePath}
                        </p>
                        <div className="flex flex-wrap gap-3">
                          <Link className="text-primary underline-offset-2 hover:underline" to={`/services/${service.id}`}>
                            Details
                          </Link>
                          <Link className="text-primary underline-offset-2 hover:underline" to={`/mappings?serviceId=${service.id}`}>
                            View mappings
                          </Link>
                        </div>
                      </td>
                      <td className="px-3 py-2">{service.environmentCode}</td>
                      <td className="px-3 py-2">
                        <span
                          className={cn(
                            'inline-flex rounded-sm px-2 py-0.5 text-xs font-medium',
                            service.status === 'RUNNING' ? 'bg-ok/15 text-ok' : 'bg-muted text-muted-foreground',
                          )}
                        >
                          {service.status}
                        </span>
                      </td>
                      <td className="px-3 py-2">
                        <div className="flex flex-wrap gap-2">
                          <Button size="sm" variant="outline" onClick={() => onToggle(service)}>
                            {service.status === 'RUNNING' ? 'Stop' : 'Start'}
                          </Button>
                          <Button size="sm" variant="outline" onClick={() => startEdit(service)}>
                            Edit
                          </Button>
                          <Button size="sm" variant="ghost" onClick={() => onDelete(service)}>
                            Delete
                          </Button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : null}
        </div>

        <Card>
          <CardHeader>
            <CardTitle>{editing ? 'Edit service' : 'Create service'}</CardTitle>
            <CardDescription>New services default to DEV and the local WireMock instance.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onSubmit}>
              <div className="space-y-1">
                <Label htmlFor="service-name">Name</Label>
                <Input id="service-name" value={name} onChange={(event) => setName(event.target.value)} required />
              </div>
              <div className="space-y-1">
                <Label htmlFor="service-path">Base path</Label>
                <Input
                  id="service-path"
                  value={basePath}
                  onChange={(event) => setBasePath(event.target.value)}
                  placeholder="/retail/accounts"
                  required
                />
              </div>
              <div className="space-y-1">
                <Label htmlFor="service-project">Project</Label>
                <Select
                  id="service-project"
                  value={selectedProjectId}
                  onChange={(event) => setFormProjectId(event.target.value)}
                  required
                >
                  <option value="">Select a project</option>
                  {projects.data?.map((project) => (
                    <option key={project.id} value={project.id}>
                      {project.name}
                    </option>
                  ))}
                </Select>
              </div>
              <div className="space-y-1">
                <Label htmlFor="service-environment">Environment</Label>
                <Select
                  id="service-environment"
                  value={environmentId}
                  onChange={(event) => setEnvironmentId(event.target.value)}
                >
                  <option value="">DEV (default)</option>
                  {environments.data?.map((environment) => (
                    <option key={environment.id} value={environment.id}>
                      {environment.code}
                    </option>
                  ))}
                </Select>
              </div>
              <div className="space-y-1">
                <Label htmlFor="service-engine">Engine instance</Label>
                <Select
                  id="service-engine"
                  value={engineInstanceId}
                  onChange={(event) => setEngineInstanceId(event.target.value)}
                >
                  <option value="">First available instance</option>
                  {engines.data?.map((engine) => (
                    <option key={engine.id} value={engine.id}>
                      {engine.name}
                    </option>
                  ))}
                </Select>
              </div>
              {formError ? <p className="text-sm text-danger">{formError}</p> : null}
              <Button type="submit" disabled={mutations.create.isPending || mutations.update.isPending}>
                {editing ? 'Save service' : 'Create service'}
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
