import { useState, type FormEvent } from 'react'

import type { Project } from '@/api/catalogue'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Textarea } from '@/components/ui/field'
import { useProjectMutations, useProjects } from '@/hooks/useCatalogue'

export function ProjectsPage() {
  const [query, setQuery] = useState('')
  const [editing, setEditing] = useState<Project | null>(null)
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [formError, setFormError] = useState<string | null>(null)
  const projects = useProjects(query.trim() || undefined)
  const mutations = useProjectMutations()

  function startCreate() {
    setEditing(null)
    setName('')
    setDescription('')
    setFormError(null)
  }

  function startEdit(project: Project) {
    setEditing(project)
    setName(project.name)
    setDescription(project.description ?? '')
    setFormError(null)
  }

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      if (editing) {
        await mutations.update.mutateAsync({ id: editing.id, input: { name, description } })
      } else {
        await mutations.create.mutateAsync({ name, description })
      }
      startCreate()
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not save the project')
    }
  }

  async function onDelete(project: Project) {
    if (!window.confirm(`Delete project “${project.name}” and its virtual services?`)) {
      return
    }
    try {
      await mutations.remove.mutateAsync(project.id)
      if (editing?.id === project.id) {
        startCreate()
      }
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not delete the project')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Projects</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Group virtual services by product or programme. Sample banking data is seeded on first start.
          </p>
        </div>
        <Button variant="outline" onClick={startCreate}>
          New project
        </Button>
      </div>

      <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_20rem]">
        <div className="space-y-3">
          <Label htmlFor="project-search">Search projects</Label>
          <Input
            id="project-search"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Retail payments"
          />

          {projects.isLoading ? <LoadingState label="Loading projects…" /> : null}
          {projects.error ? (
            <ErrorState
              title="Projects unavailable"
              message={projects.error instanceof Error ? projects.error.message : 'Could not load projects'}
              onRetry={() => projects.refetch()}
            />
          ) : null}
          {projects.data?.length === 0 ? (
            <EmptyState title="No projects" message="Create a project to hold virtual services and mappings." />
          ) : null}

          {projects.data && projects.data.length > 0 ? (
            <div className="overflow-x-auto rounded-md border border-border">
              <table className="min-w-full text-left text-sm">
                <thead className="bg-muted text-muted-foreground">
                  <tr>
                    <th className="px-3 py-2 font-medium">Name</th>
                    <th className="px-3 py-2 font-medium">Owner</th>
                    <th className="px-3 py-2 font-medium">Team</th>
                    <th className="px-3 py-2 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {projects.data.map((project) => (
                    <tr key={project.id} className="border-t border-border">
                      <td className="px-3 py-2">
                        <p className="font-medium">{project.name}</p>
                        <p className="text-muted-foreground">{project.description ?? 'No description'}</p>
                      </td>
                      <td className="px-3 py-2">{project.ownerName}</td>
                      <td className="px-3 py-2">{project.teamName ?? 'Unassigned'}</td>
                      <td className="px-3 py-2">
                        <div className="flex flex-wrap gap-2">
                          <Button size="sm" variant="outline" onClick={() => startEdit(project)}>
                            Edit
                          </Button>
                          <Button size="sm" variant="ghost" onClick={() => onDelete(project)}>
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
            <CardTitle>{editing ? 'Edit project' : 'Create project'}</CardTitle>
            <CardDescription>Projects own virtual services and inherit the signed-in owner.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onSubmit}>
              <div className="space-y-1">
                <Label htmlFor="project-name">Name</Label>
                <Input id="project-name" value={name} onChange={(event) => setName(event.target.value)} required />
              </div>
              <div className="space-y-1">
                <Label htmlFor="project-description">Description</Label>
                <Textarea
                  id="project-description"
                  value={description}
                  onChange={(event) => setDescription(event.target.value)}
                />
              </div>
              {formError ? <p className="text-sm text-danger">{formError}</p> : null}
              <Button type="submit" disabled={mutations.create.isPending || mutations.update.isPending}>
                {editing ? 'Save project' : 'Create project'}
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
