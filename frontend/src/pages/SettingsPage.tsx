import { useState, type FormEvent } from 'react'
import { useQuery } from '@tanstack/react-query'

import { fetchAudit, generateAiMappings, runTester } from '@/api/ops'
import { ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select, Textarea } from '@/components/ui/field'

export function SettingsPage() {
  const audit = useQuery({ queryKey: ['audit'], queryFn: fetchAudit })
  const [method, setMethod] = useState('GET')
  const [url, setUrl] = useState('http://localhost:8089/retail/accounts/100245781/balance')
  const [testerResult, setTesterResult] = useState<string | null>(null)
  const [document, setDocument] = useState('')
  const [generated, setGenerated] = useState<string | null>(null)
  const [formError, setFormError] = useState<string | null>(null)

  async function onTest(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      const result = await runTester({ method, url })
      setTesterResult(`${result.status} in ${result.durationMs} ms\n${result.body ?? ''}`)
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Tester request failed')
    }
  }

  async function onGenerate(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    try {
      const mappings = await generateAiMappings(document)
      setGenerated(JSON.stringify(mappings, null, 2))
    } catch (error) {
      setFormError(error instanceof Error ? error.message : 'Could not generate mappings')
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Settings</h1>
        <p className="mt-1 text-sm text-muted-foreground">Audit history, mock tester, and OpenAPI-assisted mapping generation.</p>
      </div>
      {formError ? <p className="text-sm text-danger">{formError}</p> : null}
      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>API tester</CardTitle>
            <CardDescription>Calls stay on the published mock port or the in-memory engine.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onTest}>
              <Label htmlFor="tester-method">Method</Label>
              <Select id="tester-method" value={method} onChange={(event) => setMethod(event.target.value)}>
                <option>GET</option>
                <option>POST</option>
                <option>PUT</option>
                <option>PATCH</option>
                <option>DELETE</option>
              </Select>
              <Label htmlFor="tester-url">URL</Label>
              <Input id="tester-url" value={url} onChange={(event) => setUrl(event.target.value)} required />
              <Button type="submit">Send request</Button>
            </form>
            {testerResult ? <pre className="mt-3 overflow-x-auto rounded-md bg-muted p-3 text-xs">{testerResult}</pre> : null}
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle>Generate mappings</CardTitle>
            <CardDescription>OpenSV drafts stubs from an OpenAPI document without calling an external model by default.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={onGenerate}>
              <Label htmlFor="ai-document">OpenAPI JSON</Label>
              <Textarea id="ai-document" value={document} onChange={(event) => setDocument(event.target.value)} required />
              <Button type="submit">Generate</Button>
            </form>
            {generated ? <pre className="mt-3 overflow-x-auto rounded-md bg-muted p-3 text-xs">{generated}</pre> : null}
          </CardContent>
        </Card>
      </div>
      <Card>
        <CardHeader>
          <CardTitle>Audit log</CardTitle>
          <CardDescription>Recent control-plane actions.</CardDescription>
        </CardHeader>
        <CardContent>
          {audit.isLoading ? <LoadingState label="Loading audit events…" /> : null}
          {audit.error ? <ErrorState title="Audit log unavailable" message="Could not load audit events" /> : null}
          <ul className="space-y-2 text-sm">
            {audit.data?.map((event) => (
              <li key={event.id}>
                {event.occurredAt} · {event.actorEmail} · {event.action} {event.resourceType}
                {event.detail ? ` · ${event.detail}` : ''}
              </li>
            ))}
          </ul>
        </CardContent>
      </Card>
    </div>
  )
}
