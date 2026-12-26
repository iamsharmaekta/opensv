import { useState, type FormEvent } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'

import { createEnvironment, deleteEnvironment } from '@/api/ops'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label } from '@/components/ui/field'
import { useEnvironments } from '@/hooks/useCatalogue'

export function EnvironmentsPage() {
  const queryClient = useQueryClient()
  const environments = useEnvironments()
  const [code, setCode] = useState('')
  const [name, setName] = useState('')
  const [formError, setFormError] = useState<string | null>(null)
  const create = useMutation({
    mutationFn: createEnvironment,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['environments'] }),
  })
  const remove = useMutation({
    mutationFn: deleteEnvironment,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['environments'] }),
  })

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      await create.mutateAsync({ code, name })
      setCode('')
      setName('')
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not save the environment')
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Environments</h1>
        <p className="mt-1 text-sm text-muted-foreground">DEV, SIT, UAT, and any additional deployment stages.</p>
      </div>
      <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_20rem]">
        <div className="space-y-3">
          {environments.isLoading ? <LoadingState label="Loading environments…" /> : null}
          {environments.error ? (
            <ErrorState
              title="Environments unavailable"
              message={environments.error instanceof Error ? environments.error.message : 'Could not load environments'}
            />
          ) : null}
          {environments.data?.length === 0 ? <EmptyState title="No environments" message="Create an environment for virtual services." /> : null}
          {environments.data?.map((environment) => (
            <Card key={environment.id}>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle>{environment.code}</CardTitle>
                  <CardDescription>{environment.name}</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => remove.mutate(environment.id)}>
                  Delete
                </Button>
              </CardHeader>
            </Card>
          ))}
        </div>
        <Card>
          <CardHeader>
            <CardTitle>Create environment</CardTitle>
            <CardDescription>Administrators can add stages used by virtual services.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onSubmit}>
              <div className="space-y-1">
                <Label htmlFor="environment-code">Code</Label>
                <Input id="environment-code" value={code} onChange={(event) => setCode(event.target.value)} required />
              </div>
              <div className="space-y-1">
                <Label htmlFor="environment-name">Name</Label>
                <Input id="environment-name" value={name} onChange={(event) => setName(event.target.value)} required />
              </div>
              {formError ? <p className="text-sm text-danger">{formError}</p> : null}
              <Button type="submit" disabled={create.isPending}>
                Create environment
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
