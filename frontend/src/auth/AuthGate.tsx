import { useQuery, useQueryClient } from '@tanstack/react-query'
import type { ReactNode } from 'react'

import { fetchMe } from '@/api/auth'
import { LoginPage } from '@/pages/LoginPage'

export function AuthGate({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient()
  const session = useQuery({
    queryKey: ['session'],
    queryFn: fetchMe,
    retry: false,
  })

  if (session.isLoading) {
    return <p className="p-6 text-sm text-muted-foreground">Checking session…</p>
  }

  if (session.error || !session.data) {
    return <LoginPage onLoggedIn={() => queryClient.invalidateQueries({ queryKey: ['session'] })} />
  }

  return children
}
