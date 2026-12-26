export type ComponentStatus = {
  status: 'UP' | 'DOWN' | string
  detail: string
}

export type PlatformStatus = {
  status: 'UP' | 'DOWN' | string
  checkedAt: string
  components: Record<string, ComponentStatus>
}

export async function fetchPlatformStatus(): Promise<PlatformStatus> {
  const response = await fetch('/api/v1/platform/status')
  const body = (await response.json()) as PlatformStatus
  if (!response.ok && !body?.status) {
    throw new Error('Platform status request failed')
  }
  return body
}
