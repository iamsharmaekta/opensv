import { cn } from '@/lib/utils'

export function StatusBadge({ status }: { status: string }) {
  const up = status === 'UP'
  return (
    <span
      className={cn(
        'inline-flex items-center rounded-sm px-2 py-0.5 text-xs font-medium',
        up ? 'bg-ok/15 text-ok' : 'bg-danger/15 text-danger',
      )}
    >
      {status}
    </span>
  )
}
