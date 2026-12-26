import { useQueryClient } from '@tanstack/react-query'
import { NavLink, Outlet } from 'react-router'
import {
  Activity,
  Boxes,
  FileJson,
  FolderKanban,
  LayoutDashboard,
  Moon,
  ScrollText,
  Settings,
  Sun,
  Users,
  Waypoints,
} from 'lucide-react'
import { useTheme } from 'next-themes'

import { logout } from '@/api/auth'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

const NAV = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/projects', label: 'Projects', icon: FolderKanban },
  { to: '/services', label: 'Virtual Services', icon: Boxes },
  { to: '/mappings', label: 'API Mappings', icon: Waypoints },
  { to: '/specifications', label: 'API Specifications', icon: FileJson },
  { to: '/scenarios', label: 'Scenarios', icon: Activity },
  { to: '/requests', label: 'Request Logs', icon: ScrollText },
  { to: '/environments', label: 'Environments', icon: Boxes },
  { to: '/teams', label: 'Teams and Users', icon: Users },
  { to: '/settings', label: 'Settings', icon: Settings },
]

export function AppShell() {
  const { theme, setTheme } = useTheme()
  const queryClient = useQueryClient()

  return (
    <div className="flex min-h-screen bg-background text-foreground">
      <aside className="hidden w-64 shrink-0 flex-col bg-sidebar text-sidebar-foreground md:flex">
        <div className="border-b border-white/10 px-5 py-5">
          <p className="text-xs uppercase tracking-[0.2em] text-white/60">OpenSV</p>
          <p className="mt-1 text-lg font-semibold">Service virtualisation</p>
        </div>
        <nav className="flex flex-1 flex-col gap-1 p-3" aria-label="Primary">
          {NAV.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              className={({ isActive }) =>
                cn(
                  'flex items-center gap-2 rounded-md px-3 py-2 text-sm text-white/75 hover:bg-white/10 hover:text-white',
                  isActive && 'bg-white/10 text-white',
                )
              }
            >
              <item.icon className="h-4 w-4" aria-hidden="true" />
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex items-center justify-between border-b border-border px-4 py-3 md:px-6">
          <div>
            <p className="text-sm font-medium md:hidden">OpenSV</p>
            <p className="hidden text-sm font-medium md:block">Control plane</p>
            <p className="text-xs text-muted-foreground">WireMock stays behind the OpenSV API</p>
          </div>
          <div className="flex items-center gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={async () => {
                await logout()
                await queryClient.invalidateQueries({ queryKey: ['session'] })
              }}
            >
              Sign out
            </Button>
            <Button
              variant="outline"
              size="icon"
              aria-label="Toggle colour theme"
              onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}
            >
              <Sun className="h-4 w-4 dark:hidden" />
              <Moon className="hidden h-4 w-4 dark:block" />
            </Button>
          </div>
        </header>
        <nav className="flex gap-2 overflow-x-auto border-b border-border px-4 py-2 md:hidden" aria-label="Primary mobile">
          {NAV.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              className={({ isActive }) =>
                cn(
                  'shrink-0 rounded-md px-2.5 py-1.5 text-xs text-muted-foreground hover:bg-muted hover:text-foreground',
                  isActive && 'bg-muted text-foreground',
                )
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
        <main className="flex-1 p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
