import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'

import { applyScenario, fetchScenarios } from '@/api/ops'
import { ErrorState, LoadingState } from '@/components/QueryState'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Label, Select } from '@/components/ui/field'
import { useServices } from '@/hooks/useCatalogue'

export function ScenariosPage() {
  const queryClient = useQueryClient()
  const scenarios = useQuery({ queryKey: ['scenarios'], queryFn: fetchScenarios })
  const services = useServices()
  const [serviceId, setServiceId] = useState('')
  const apply = useMutation({
    mutationFn: ({ id, targetServiceId }: { id: string; targetServiceId: string }) => applyScenario(id, targetServiceId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['mappings'] }),
  })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Scenarios</h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Apply a reusable response, latency, or fault profile to every mapping on a service.
        </p>
      </div>
      <div className="max-w-md space-y-1">
        <Label htmlFor="scenario-service">Target service</Label>
        <Select id="scenario-service" value={serviceId} onChange={(event) => setServiceId(event.target.value)}>
          <option value="">Select a service</option>
          {services.data?.map((service) => (
            <option key={service.id} value={service.id}>
              {service.name}
            </option>
          ))}
        </Select>
      </div>
      {scenarios.isLoading ? <LoadingState label="Loading scenarios…" /> : null}
      {scenarios.error ? (
        <ErrorState
          title="Scenarios unavailable"
          message={scenarios.error instanceof Error ? scenarios.error.message : 'Could not load scenarios'}
        />
      ) : null}
      <div className="grid gap-4 md:grid-cols-2">
        {scenarios.data?.map((scenario) => (
          <Card key={scenario.id}>
            <CardHeader>
              <CardTitle>{scenario.name}</CardTitle>
              <CardDescription>{scenario.description}</CardDescription>
            </CardHeader>
            <CardContent className="flex items-center justify-between gap-3">
              <p className="text-sm text-muted-foreground">
                {scenario.kind}
                {scenario.httpStatus ? ` · HTTP ${scenario.httpStatus}` : ''}
                {scenario.delayMs ? ` · ${scenario.delayMs} ms` : ''}
              </p>
              <Button
                variant="outline"
                disabled={!serviceId || apply.isPending}
                onClick={() => apply.mutate({ id: scenario.id, targetServiceId: serviceId })}
              >
                Apply
              </Button>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  )
}
