import { Card, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

export function ComingSoonPage({ title }: { title: string }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>{title}</CardTitle>
        <CardDescription>
          This area is reserved for a later OpenSV phase.
        </CardDescription>
      </CardHeader>
    </Card>
  )
}
