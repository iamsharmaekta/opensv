import { useQuery } from '@tanstack/react-query'

import { fetchPlatformStatus } from '@/api/platform'

export function usePlatformStatus() {
  return useQuery({
    queryKey: ['platform-status'],
    queryFn: fetchPlatformStatus,
    refetchInterval: 10_000,
  })
}
