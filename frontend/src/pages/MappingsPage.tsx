import { useState, type FormEvent } from 'react'
import { useSearchParams } from 'react-router'

import type { ApiMapping, ApiMappingInput, HttpMethodName } from '@/api/catalogue'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select, Textarea } from '@/components/ui/field'
import { useMappingMutations, useMappings, useServices } from '@/hooks/useCatalogue'

const METHODS: HttpMethodName[] = ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'HEAD', 'OPTIONS']

const EMPTY_FORM: ApiMappingInput = {
  httpMethod: 'GET',
  urlPattern: '',
  queryParameters: '',
  requestHeaders: '',
  bodyPattern: '',
  responseStatus: 200,
  responseHeaders: '{"Content-Type":"application/json"}',
  responseBody: '',
  fixedDelayMs: 0,
  priority: 5,
  faultType: '',
  templatingEnabled: false,
}

export function MappingsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const serviceId = searchParams.get('serviceId') ?? ''
  const [editing, setEditing] = useState<ApiMapping | null>(null)
  const [form, setForm] = useState<ApiMappingInput>(EMPTY_FORM)
  const [formServiceId, setFormServiceId] = useState('')
  const [importText, setImportText] = useState('')
  const [formError, setFormError] = useState<string | null>(null)

  const services = useServices()
  const mappings = useMappings(serviceId || undefined)
  const mutations = useMappingMutations()
  const selectedServiceId = formServiceId || serviceId || services.data?.[0]?.id || ''

  function startCreate() {
    setEditing(null)
    setForm(EMPTY_FORM)
    setFormServiceId(serviceId || services.data?.[0]?.id || '')
    setFormError(null)
  }

  function startEdit(mapping: ApiMapping) {
    setEditing(mapping)
    setFormServiceId(mapping.virtualServiceId)
    setForm({
      httpMethod: mapping.httpMethod,
      urlPattern: mapping.urlPattern,
      queryParameters: mapping.queryParameters ?? '',
      requestHeaders: mapping.requestHeaders ?? '',
      bodyPattern: mapping.bodyPattern ?? '',
      responseStatus: mapping.responseStatus,
      responseHeaders: mapping.responseHeaders ?? '',
      responseBody: mapping.responseBody ?? '',
      fixedDelayMs: mapping.fixedDelayMs,
      priority: mapping.priority,
      faultType: mapping.faultType ?? '',
      templatingEnabled: mapping.templatingEnabled,
    })
    setFormError(null)
  }

  function updateField<K extends keyof ApiMappingInput>(key: K, value: ApiMappingInput[K]) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      if (editing) {
        await mutations.update.mutateAsync({ id: editing.id, input: form })
      } else {
        await mutations.create.mutateAsync({ serviceId: selectedServiceId, input: form })
      }
      startCreate()
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not save the mapping')
    }
  }

  async function onDelete(mapping: ApiMapping) {
    if (!window.confirm(`Delete mapping ${mapping.httpMethod} ${mapping.urlPattern}?`)) {
      return
    }
    try {
      await mutations.remove.mutateAsync(mapping.id)
      if (editing?.id === mapping.id) {
        startCreate()
      }
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not delete the mapping')
    }
  }

  async function onExport() {
    if (!serviceId) {
      setFormError('Select a virtual service before exporting mappings')
      return
    }
    try {
      const exported = await mutations.exportMappings.mutateAsync(serviceId)
      const blob = new Blob([JSON.stringify(exported, null, 2)], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `opensv-mappings-${serviceId}.json`
      link.click()
      URL.revokeObjectURL(url)
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not export mappings')
    }
  }

  async function onImport() {
    const targetServiceId = selectedServiceId
    if (!targetServiceId) {
      setFormError('Select a virtual service before importing mappings')
      return
    }
    try {
      const parsed = JSON.parse(importText) as ApiMappingInput[] | { mappings: ApiMappingInput[] }
      const mappingsToImport = Array.isArray(parsed) ? parsed : parsed.mappings
      await mutations.importMappings.mutateAsync({ serviceId: targetServiceId, mappings: mappingsToImport })
      setImportText('')
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not import mappings')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">API mappings</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Matchers, templated bodies, delays, and faults are stored here and deployed when the service is running.
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Button variant="outline" onClick={onExport}>
            Export
          </Button>
          <Button variant="outline" onClick={startCreate}>
            New mapping
          </Button>
        </div>
      </div>

      <div className="grid gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-3">
          <Label htmlFor="mapping-service-filter">Filter by virtual service</Label>
          <Select
            id="mapping-service-filter"
            value={serviceId}
            onChange={(event) => {
              const next = event.target.value
              setSearchParams(next ? { serviceId: next } : {})
            }}
          >
            <option value="">All services</option>
            {services.data?.map((service) => (
              <option key={service.id} value={service.id}>
                {service.name}
              </option>
            ))}
          </Select>

          {mappings.isLoading ? <LoadingState label="Loading mappings…" /> : null}
          {mappings.error ? (
            <ErrorState
              title="Mappings unavailable"
              message={mappings.error instanceof Error ? mappings.error.message : 'Could not load mappings'}
              onRetry={() => mappings.refetch()}
            />
          ) : null}
          {mappings.data?.length === 0 ? (
            <EmptyState title="No mappings" message="Create a mapping or import a JSON list for the selected service." />
          ) : null}

          {mappings.data && mappings.data.length > 0 ? (
            <div className="overflow-x-auto rounded-md border border-border">
              <table className="min-w-full text-left text-sm">
                <thead className="bg-muted text-muted-foreground">
                  <tr>
                    <th className="px-3 py-2 font-medium">Request</th>
                    <th className="px-3 py-2 font-medium">Response</th>
                    <th className="px-3 py-2 font-medium">Priority</th>
                    <th className="px-3 py-2 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {mappings.data.map((mapping) => (
                    <tr key={mapping.id} className="border-t border-border">
                      <td className="px-3 py-2">
                        <p className="font-medium">
                          {mapping.httpMethod} {mapping.urlPattern}
                        </p>
                        <p className="text-muted-foreground">{mapping.virtualServiceName}</p>
                      </td>
                      <td className="px-3 py-2">
                        {mapping.responseStatus}
                        {mapping.fixedDelayMs ? ` · ${mapping.fixedDelayMs} ms` : ''}
                      </td>
                      <td className="px-3 py-2">{mapping.priority}</td>
                      <td className="px-3 py-2">
                        <div className="flex flex-wrap gap-2">
                          <Button size="sm" variant="outline" onClick={() => startEdit(mapping)}>
                            Edit
                          </Button>
                          <Button size="sm" variant="ghost" onClick={() => onDelete(mapping)}>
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

        <div className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>{editing ? 'Edit mapping' : 'Create mapping'}</CardTitle>
              <CardDescription>JSON fields must be valid objects when provided.</CardDescription>
            </CardHeader>
            <CardContent>
              <form className="space-y-3" onSubmit={onSubmit}>
                {!editing ? (
                  <div className="space-y-1">
                    <Label htmlFor="mapping-service">Virtual service</Label>
                    <Select
                      id="mapping-service"
                      value={selectedServiceId}
                      onChange={(event) => setFormServiceId(event.target.value)}
                      required
                    >
                      <option value="">Select a service</option>
                      {services.data?.map((service) => (
                        <option key={service.id} value={service.id}>
                          {service.name}
                        </option>
                      ))}
                    </Select>
                  </div>
                ) : null}
                <div className="grid grid-cols-2 gap-2">
                  <div className="space-y-1">
                    <Label htmlFor="mapping-method">Method</Label>
                    <Select
                      id="mapping-method"
                      value={form.httpMethod}
                      onChange={(event) => updateField('httpMethod', event.target.value as HttpMethodName)}
                    >
                      {METHODS.map((method) => (
                        <option key={method} value={method}>
                          {method}
                        </option>
                      ))}
                    </Select>
                  </div>
                  <div className="space-y-1">
                    <Label htmlFor="mapping-status">Status</Label>
                    <Input
                      id="mapping-status"
                      type="number"
                      min={100}
                      max={599}
                      value={form.responseStatus}
                      onChange={(event) => updateField('responseStatus', Number(event.target.value))}
                      required
                    />
                  </div>
                </div>
                <div className="space-y-1">
                  <Label htmlFor="mapping-path">URL pattern</Label>
                  <Input
                    id="mapping-path"
                    value={form.urlPattern}
                    onChange={(event) => updateField('urlPattern', event.target.value)}
                    required
                  />
                </div>
                <div className="space-y-1">
                  <Label htmlFor="mapping-headers">Response headers JSON</Label>
                  <Textarea
                    id="mapping-headers"
                    value={form.responseHeaders}
                    onChange={(event) => updateField('responseHeaders', event.target.value)}
                  />
                </div>
                <div className="space-y-1">
                  <Label htmlFor="mapping-body">Response body</Label>
                  <Textarea
                    id="mapping-body"
                    value={form.responseBody}
                    onChange={(event) => updateField('responseBody', event.target.value)}
                  />
                </div>
                <div className="space-y-1">
                  <Label htmlFor="mapping-fault">Fault</Label>
                  <Select
                    id="mapping-fault"
                    value={form.faultType ?? ''}
                    onChange={(event) => updateField('faultType', event.target.value)}
                  >
                    <option value="">None</option>
                    <option value="CONNECTION_RESET_BY_PEER">Connection reset</option>
                    <option value="EMPTY_RESPONSE">Empty response</option>
                    <option value="MALFORMED_RESPONSE_CHUNK">Malformed chunk</option>
                    <option value="RANDOM_DATA_THEN_CLOSE">Random data then close</option>
                  </Select>
                </div>
                <label className="flex items-center gap-2 text-sm">
                  <input
                    type="checkbox"
                    checked={Boolean(form.templatingEnabled)}
                    onChange={(event) => updateField('templatingEnabled', event.target.checked)}
                  />
                  Enable response templating
                </label>
                <div className="grid grid-cols-2 gap-2">
                  <div className="space-y-1">
                    <Label htmlFor="mapping-delay">Delay ms</Label>
                    <Input
                      id="mapping-delay"
                      type="number"
                      min={0}
                      value={form.fixedDelayMs}
                      onChange={(event) => updateField('fixedDelayMs', Number(event.target.value))}
                    />
                  </div>
                  <div className="space-y-1">
                    <Label htmlFor="mapping-priority">Priority</Label>
                    <Input
                      id="mapping-priority"
                      type="number"
                      min={1}
                      max={10}
                      value={form.priority}
                      onChange={(event) => updateField('priority', Number(event.target.value))}
                    />
                  </div>
                </div>
                {formError ? <p className="text-sm text-danger">{formError}</p> : null}
                <Button type="submit" disabled={mutations.create.isPending || mutations.update.isPending}>
                  {editing ? 'Save mapping' : 'Create mapping'}
                </Button>
              </form>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Import mappings</CardTitle>
              <CardDescription>Paste a JSON array, or an object with a mappings array.</CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
              <Label htmlFor="mapping-import">Mapping JSON</Label>
              <Textarea
                id="mapping-import"
                value={importText}
                onChange={(event) => setImportText(event.target.value)}
                placeholder='[{"httpMethod":"GET","urlPattern":"/health","responseStatus":200,"fixedDelayMs":0,"priority":5}]'
              />
              <Button variant="outline" onClick={onImport} disabled={mutations.importMappings.isPending}>
                Import
              </Button>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  )
}
