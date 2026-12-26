import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'

import { createSpecification, fetchSpecifications, generateFromSpecification } from '@/api/ops'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select, Textarea } from '@/components/ui/field'
import { useProjects, useServices } from '@/hooks/useCatalogue'

export function SpecificationsPage() {
  const queryClient = useQueryClient()
  const specifications = useQuery({ queryKey: ['specifications'], queryFn: fetchSpecifications })
  const projects = useProjects()
  const services = useServices()
  const [projectId, setProjectId] = useState('')
  const [name, setName] = useState('')
  const [versionLabel, setVersionLabel] = useState('1.0.0')
  const [document, setDocument] = useState('')
  const [serviceId, setServiceId] = useState('')
  const [formError, setFormError] = useState<string | null>(null)

  const create = useMutation({
    mutationFn: createSpecification,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['specifications'] }),
  })
  const generate = useMutation({
    mutationFn: ({ id, targetServiceId }: { id: string; targetServiceId: string }) =>
      generateFromSpecification(id, targetServiceId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['mappings'] }),
  })

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      await create.mutateAsync({
        projectId: projectId || projects.data?.[0]?.id || '',
        name,
        versionLabel,
        document,
      })
      setName('')
      setDocument('')
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not save the specification')
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">API specifications</h1>
        <p className="mt-1 text-sm text-muted-foreground">Import OpenAPI JSON and generate mappings for a virtual service.</p>
      </div>
      {specifications.isLoading ? <LoadingState label="Loading specifications…" /> : null}
      {specifications.error ? (
        <ErrorState
          title="Specifications unavailable"
          message={specifications.error instanceof Error ? specifications.error.message : 'Could not load specifications'}
        />
      ) : null}
      {specifications.data?.length === 0 ? (
        <EmptyState title="No specifications" message="Paste an OpenAPI document to generate mappings." />
      ) : null}
      <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-3">
          <Label htmlFor="spec-service">Generate into service</Label>
          <Select id="spec-service" value={serviceId} onChange={(event) => setServiceId(event.target.value)}>
            <option value="">Select a service</option>
            {services.data?.map((service) => (
              <option key={service.id} value={service.id}>
                {service.name}
              </option>
            ))}
          </Select>
          {specifications.data?.map((specification) => (
            <Card key={specification.id}>
              <CardHeader>
                <CardTitle>
                  {specification.name} {specification.versionLabel}
                </CardTitle>
                <CardDescription>{specification.projectName}</CardDescription>
              </CardHeader>
              <CardContent>
                <Button
                  variant="outline"
                  disabled={!serviceId || generate.isPending}
                  onClick={() => generate.mutate({ id: specification.id, targetServiceId: serviceId })}
                >
                  Generate mappings
                </Button>
              </CardContent>
            </Card>
          ))}
        </div>
        <Card>
          <CardHeader>
            <CardTitle>Import OpenAPI</CardTitle>
            <CardDescription>JSON documents only. YAML can be converted before import.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onSubmit}>
              <div className="space-y-1">
                <Label htmlFor="spec-project">Project</Label>
                <Select id="spec-project" value={projectId || projects.data?.[0]?.id || ''} onChange={(event) => setProjectId(event.target.value)}>
                  {projects.data?.map((project) => (
                    <option key={project.id} value={project.id}>
                      {project.name}
                    </option>
                  ))}
                </Select>
              </div>
              <div className="space-y-1">
                <Label htmlFor="spec-name">Name</Label>
                <Input id="spec-name" value={name} onChange={(event) => setName(event.target.value)} required />
              </div>
              <div className="space-y-1">
                <Label htmlFor="spec-version">Version</Label>
                <Input id="spec-version" value={versionLabel} onChange={(event) => setVersionLabel(event.target.value)} required />
              </div>
              <div className="space-y-1">
                <Label htmlFor="spec-document">OpenAPI JSON</Label>
                <Textarea id="spec-document" value={document} onChange={(event) => setDocument(event.target.value)} required />
              </div>
              {formError ? <p className="text-sm text-danger">{formError}</p> : null}
              <Button type="submit" disabled={create.isPending}>
                Save specification
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
