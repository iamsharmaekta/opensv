import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'

import { DashboardPage } from './DashboardPage'

vi.stubGlobal(
  'fetch',
  vi.fn(async (input: RequestInfo | URL) => {
    const url = String(input)
    if (url.includes('/api/v1/platform/summary')) {
      return {
        ok: true,
        status: 200,
        text: async () =>
          JSON.stringify({
            projects: 1,
            virtualServices: 1,
            activeVirtualServices: 0,
            apiMappings: 1,
          }),
      }
    }
    return {
      ok: true,
      status: 200,
      json: async () => ({
        status: 'UP',
        checkedAt: '2026-12-25T00:00:00Z',
        components: {
          backend: { status: 'UP', detail: 'OpenSV API is running' },
          database: { status: 'UP', detail: 'PostgreSQL accepted a query' },
          wiremock: { status: 'UP', detail: 'WireMock admin health endpoint responded' },
        },
      }),
      text: async () =>
        JSON.stringify({
          status: 'UP',
          checkedAt: '2026-12-25T00:00:00Z',
          components: {
            backend: { status: 'UP', detail: 'OpenSV API is running' },
            database: { status: 'UP', detail: 'PostgreSQL accepted a query' },
            wiremock: { status: 'UP', detail: 'WireMock admin health endpoint responded' },
          },
        }),
    }
  }),
)

describe('DashboardPage', () => {
  it('renders live component health from the API', async () => {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } })
    render(
      <QueryClientProvider client={client}>
        <DashboardPage />
      </QueryClientProvider>,
    )

    expect(await screen.findByText('Control plane API')).toBeInTheDocument()
    expect(screen.getByText('PostgreSQL')).toBeInTheDocument()
    expect(screen.getByText('WireMock engine')).toBeInTheDocument()
    expect(screen.getAllByText('UP').length).toBeGreaterThan(0)
    expect(await screen.findByText('Projects')).toBeInTheDocument()
    expect(screen.getByText('API mappings')).toBeInTheDocument()
  })
})
