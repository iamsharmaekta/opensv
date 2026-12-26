import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'

import { createTeam, createUser, fetchTeams, fetchUsers } from '@/api/ops'
import { ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select } from '@/components/ui/field'

export function TeamsPage() {
  const queryClient = useQueryClient()
  const teams = useQuery({ queryKey: ['teams'], queryFn: fetchTeams })
  const users = useQuery({ queryKey: ['users'], queryFn: fetchUsers })
  const [teamName, setTeamName] = useState('')
  const [email, setEmail] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [password, setPassword] = useState('')
  const [roleName, setRoleName] = useState('DEVELOPER')
  const [formError, setFormError] = useState<string | null>(null)
  const addTeam = useMutation({
    mutationFn: createTeam,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['teams'] }),
  })
  const addUser = useMutation({
    mutationFn: createUser,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['users'] }),
  })

  async function onCreateTeam(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      await addTeam.mutateAsync(teamName)
      setTeamName('')
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not create the team')
    }
  }

  async function onCreateUser(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      await addUser.mutateAsync({ email, displayName, password, roleName })
      setEmail('')
      setDisplayName('')
      setPassword('')
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not create the user')
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Teams and users</h1>
        <p className="mt-1 text-sm text-muted-foreground">Administrators manage teams, accounts, and roles.</p>
      </div>
      {teams.isLoading || users.isLoading ? <LoadingState label="Loading teams and users…" /> : null}
      {teams.error || users.error ? (
        <ErrorState title="Directory unavailable" message="Could not load teams or users. Administrator access is required." />
      ) : null}
      {formError ? <p className="text-sm text-danger">{formError}</p> : null}
      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Teams</CardTitle>
            <CardDescription>Teams own projects in the catalogue.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            <ul className="space-y-1 text-sm">
              {teams.data?.map((team) => (
                <li key={team.id}>{team.name}</li>
              ))}
            </ul>
            <form className="space-y-2" onSubmit={onCreateTeam}>
              <Label htmlFor="team-name">New team</Label>
              <Input id="team-name" value={teamName} onChange={(event) => setTeamName(event.target.value)} required />
              <Button type="submit">Create team</Button>
            </form>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle>Users</CardTitle>
            <CardDescription>Roles are VIEWER, DEVELOPER, and ADMIN.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            <ul className="space-y-1 text-sm">
              {users.data?.map((user) => (
                <li key={user.id}>
                  {user.displayName} · {user.email} · {user.roleName}
                </li>
              ))}
            </ul>
            <form className="space-y-2" onSubmit={onCreateUser}>
              <Label htmlFor="user-email">Email</Label>
              <Input id="user-email" type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
              <Label htmlFor="user-name">Display name</Label>
              <Input id="user-name" value={displayName} onChange={(event) => setDisplayName(event.target.value)} required />
              <Label htmlFor="user-password">Password</Label>
              <Input id="user-password" type="password" value={password} onChange={(event) => setPassword(event.target.value)} required />
              <Label htmlFor="user-role">Role</Label>
              <Select id="user-role" value={roleName} onChange={(event) => setRoleName(event.target.value)}>
                <option value="VIEWER">VIEWER</option>
                <option value="DEVELOPER">DEVELOPER</option>
                <option value="ADMIN">ADMIN</option>
              </Select>
              <Button type="submit">Create user</Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
