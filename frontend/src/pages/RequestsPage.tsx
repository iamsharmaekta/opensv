import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'

import { fetchAnalytics, fetchRequests } from '@/api/ops'
import { EmptyState, ErrorState, LoadingState } from '@/components/QueryState'
import { Card, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input, Label, Select } from '@/components/ui/field'
import { useServices } from '@/hooks/useCatalogue'

export function RequestsPage() {
  const [serviceId, setServiceId] = useState('')
  const [query, setQuery] = useState('')
  const services = useServices()
  const requests = useQuery({
    queryKey: ['requests', serviceId, query],
    queryFn: () => fetchRequests(serviceId || undefined, query || undefined),
    refetchInterval: 4000,
  })
  const analytics = useQuery({ queryKey: ['analytics'], queryFn: fetchAnalytics, refetchInterval: 4000 })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Request logs</h1>
        <p className="mt-1 text-sm text-muted-foreground">Journal entries imported from the virtualisation engines.</p>
      </div>
      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <CardHeader>
            <CardDescription>Request volume</CardDescription>
            <CardTitle>{analytics.data?.requestVolume ?? '…'}</CardTitle>
          </CardHeader>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Errors</CardDescription>
            <CardTitle>{analytics.data?.errorCount ?? '…'}</CardTitle>
          </CardHeader>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Average duration</CardDescription>
            <CardTitle>{analytics.data ? `${analytics.data.averageDurationMs} ms` : '…'}</CardTitle>
          </CardHeader>
        </Card>
      </div>
      <div className="grid gap-3 md:grid-cols-2">
        <div className="space-y-1">
          <Label htmlFor="request-service">Service</Label>
          <Select id="request-service" value={serviceId} onChange={(event) => setServiceId(event.target.value)}>
            <option value="">All services</option>
            {services.data?.map((service) => (
              <option key={service.id} value={service.id}>
                {service.name}
              </option>
            ))}
          </Select>
        </div>
        <div className="space-y-1">
          <Label htmlFor="request-search">Search</Label>
          <Input id="request-search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="/retail/accounts" />
        </div>
      </div>
      {requests.isLoading ? <LoadingState label="Loading request logs…" /> : null}
      {requests.error ? (
        <ErrorState
          title="Request logs unavailable"
          message={requests.error instanceof Error ? requests.error.message : 'Could not load request logs'}
        />
      ) : null}
      {requests.data?.length === 0 ? (
        <EmptyState title="No requests yet" message="Start a service and send traffic to the mock port." />
      ) : null}
      {requests.data && requests.data.length > 0 ? (
        <div className="overflow-x-auto rounded-md border border-border">
          <table className="min-w-full text-left text-sm">
            <thead className="bg-muted text-muted-foreground">
              <tr>
                <th className="px-3 py-2 font-medium">Request</th>
                <th className="px-3 py-2 font-medium">Service</th>
                <th className="px-3 py-2 font-medium">Status</th>
                <th className="px-3 py-2 font-medium">Duration</th>
              </tr>
            </thead>
            <tbody>
              {requests.data.map((entry) => (
                <tr key={entry.id} className="border-t border-border">
                  <td className="px-3 py-2">
                    {entry.httpMethod} {entry.requestUrl}
                  </td>
                  <td className="px-3 py-2">{entry.virtualServiceName ?? 'Unmatched'}</td>
                  <td className="px-3 py-2">{entry.responseStatus ?? '—'}</td>
                  <td className="px-3 py-2">{entry.durationMs == null ? '—' : `${entry.durationMs} ms`}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}
    </div>
  )
}
