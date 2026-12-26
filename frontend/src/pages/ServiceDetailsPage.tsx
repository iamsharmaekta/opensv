import { Link, useParams } from 'react-router'
import { useQuery } from '@tanstack/react-query'

import { fetchService } from '@/api/catalogue'
import { ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { useMappings, useServiceMutations } from '@/hooks/useCatalogue'

export function ServiceDetailsPage() {
  const { serviceId = '' } = useParams()
  const service = useQuery({
    queryKey: ['service', serviceId],
    queryFn: () => fetchService(serviceId),
    enabled: Boolean(serviceId),
  })
  const mappings = useMappings(serviceId)
  const mutations = useServiceMutations()

  if (service.isLoading) {
    return <LoadingState label="Loading virtual service…" />
  }
  if (service.error || !service.data) {
    return (
      <ErrorState
        title="Virtual service unavailable"
        message={service.error instanceof Error ? service.error.message : 'Could not load the virtual service'}
        onRetry={() => service.refetch()}
      />
    )
  }

  const current = service.data

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">{current.name}</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            {current.projectName} · {current.basePath} · {current.engineInstanceName}
          </p>
        </div>
        <div className="flex gap-2">
          <Button
            variant="outline"
            onClick={() =>
              current.status === 'RUNNING' ? mutations.stop.mutate(current.id) : mutations.start.mutate(current.id)
            }
          >
            {current.status === 'RUNNING' ? 'Stop' : 'Start'}
          </Button>
          <Link className="inline-flex h-9 items-center rounded-md border border-border px-3 text-sm" to={`/mappings?serviceId=${current.id}`}>
            Edit mappings
          </Link>
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <Card>
          <CardHeader>
            <CardDescription>Status</CardDescription>
            <CardTitle>{current.status}</CardTitle>
          </CardHeader>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Environment</CardDescription>
            <CardTitle>{current.environmentCode}</CardTitle>
          </CardHeader>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Mappings</CardDescription>
            <CardTitle>{mappings.data?.length ?? '…'}</CardTitle>
          </CardHeader>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Published mappings</CardTitle>
          <CardDescription>Starting the service deploys these stubs to the assigned engine.</CardDescription>
        </CardHeader>
        <CardContent>
          <ul className="space-y-2 text-sm">
            {mappings.data?.map((mapping) => (
              <li key={mapping.id}>
                {mapping.httpMethod} {mapping.urlPattern} → {mapping.responseStatus}
              </li>
            ))}
          </ul>
        </CardContent>
      </Card>
    </div>
  )
}
