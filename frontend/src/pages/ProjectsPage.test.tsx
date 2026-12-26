import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'

import { ProjectsPage } from './ProjectsPage'

vi.stubGlobal(
  'fetch',
  vi.fn(async () => ({
    ok: true,
    status: 200,
    text: async () =>
      JSON.stringify([
        {
          id: '60000000-0000-0000-0000-000000000001',
          name: 'Retail payments',
          description: 'Virtual APIs for account balances',
          ownerName: 'Local developer',
          teamName: 'Retail payments',
          createdAt: '2026-12-25T00:00:00Z',
          updatedAt: '2026-12-25T00:00:00Z',
        },
      ]),
  })),
)

describe('ProjectsPage', () => {
  it('lists projects from the catalogue API', async () => {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } })
    render(
      <QueryClientProvider client={client}>
        <ProjectsPage />
      </QueryClientProvider>,
    )

    expect(await screen.findByRole('heading', { name: 'Projects' })).toBeInTheDocument()
    expect(await screen.findByText('Virtual APIs for account balances')).toBeInTheDocument()
    expect(screen.getByText('Local developer')).toBeInTheDocument()
  })
})
