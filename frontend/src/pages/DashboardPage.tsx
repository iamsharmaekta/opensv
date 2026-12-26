import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { StatusBadge } from '@/components/StatusBadge'
import { useQuery } from '@tanstack/react-query'

import { fetchAnalytics } from '@/api/ops'
import { useSummary } from '@/hooks/useCatalogue'
import { usePlatformStatus } from '@/hooks/usePlatformStatus'

const COMPONENT_LABELS: Record<string, string> = {
  backend: 'Control plane API',
  database: 'PostgreSQL',
  wiremock: 'WireMock engine',
}

export function DashboardPage() {
  const { data, error, isLoading, refetch, isFetching } = usePlatformStatus()
  const summary = useSummary()
  const analytics = useQuery({ queryKey: ['analytics'], queryFn: fetchAnalytics })

  if (isLoading) {
    return <p className="text-sm text-muted-foreground">Checking platform health…</p>
  }

  if (error || !data) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Platform status unavailable</CardTitle>
          <CardDescription>The UI could not reach the OpenSV API.</CardDescription>
        </CardHeader>
        <CardContent>
          <Button onClick={() => refetch()}>Retry</Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Platform health</h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Live status from the control plane, with catalogue counts from PostgreSQL.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <StatusBadge status={data.status} />
          <Button variant="outline" onClick={() => refetch()} disabled={isFetching}>
            Refresh
          </Button>
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        {Object.entries(data.components).map(([key, component]) => (
          <Card key={key}>
            <CardHeader>
              <div className="flex items-center justify-between gap-2">
                <CardTitle>{COMPONENT_LABELS[key] ?? key}</CardTitle>
                <StatusBadge status={component.status} />
              </div>
              <CardDescription>{component.detail}</CardDescription>
            </CardHeader>
          </Card>
        ))}
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <SummaryCard label="Projects" value={summary.data?.projects} loading={summary.isLoading} />
        <SummaryCard label="Virtual services" value={summary.data?.virtualServices} loading={summary.isLoading} />
        <SummaryCard label="Running services" value={summary.data?.activeVirtualServices} loading={summary.isLoading} />
        <SummaryCard label="API mappings" value={summary.data?.apiMappings} loading={summary.isLoading} />
      </div>

      <div className="grid gap-4 sm:grid-cols-3">
        <SummaryCard label="Recorded requests" value={analytics.data?.requestVolume} loading={analytics.isLoading} />
        <SummaryCard label="Error responses" value={analytics.data?.errorCount} loading={analytics.isLoading} />
        <SummaryCard label="Average duration ms" value={analytics.data?.averageDurationMs} loading={analytics.isLoading} />
      </div>
    </div>
  )
}

function SummaryCard({ label, value, loading }: { label: string; value?: number; loading: boolean }) {
  return (
    <Card>
      <CardHeader>
        <CardDescription>{label}</CardDescription>
        <CardTitle>{loading ? '…' : (value ?? '—')}</CardTitle>
      </CardHeader>
    </Card>
  )
}
