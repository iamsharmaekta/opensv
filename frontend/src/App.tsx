import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from 'next-themes'
import { BrowserRouter, Route, Routes } from 'react-router'

import { AuthGate } from '@/auth/AuthGate'
import { AppShell } from '@/components/AppShell'
import { DashboardPage } from '@/pages/DashboardPage'
import { EnvironmentsPage } from '@/pages/EnvironmentsPage'
import { MappingsPage } from '@/pages/MappingsPage'
import { ProjectsPage } from '@/pages/ProjectsPage'
import { RequestsPage } from '@/pages/RequestsPage'
import { ScenariosPage } from '@/pages/ScenariosPage'
import { ServiceDetailsPage } from '@/pages/ServiceDetailsPage'
import { ServicesPage } from '@/pages/ServicesPage'
import { SettingsPage } from '@/pages/SettingsPage'
import { SpecificationsPage } from '@/pages/SpecificationsPage'
import { TeamsPage } from '@/pages/TeamsPage'

const queryClient = new QueryClient()

export default function App() {
  return (
    <ThemeProvider attribute="class" defaultTheme="light" enableSystem>
      <QueryClientProvider client={queryClient}>
        <AuthGate>
          <BrowserRouter>
            <Routes>
              <Route element={<AppShell />}>
                <Route index element={<DashboardPage />} />
                <Route path="projects" element={<ProjectsPage />} />
                <Route path="services" element={<ServicesPage />} />
                <Route path="services/:serviceId" element={<ServiceDetailsPage />} />
                <Route path="mappings" element={<MappingsPage />} />
                <Route path="specifications" element={<SpecificationsPage />} />
                <Route path="scenarios" element={<ScenariosPage />} />
                <Route path="requests" element={<RequestsPage />} />
                <Route path="environments" element={<EnvironmentsPage />} />
                <Route path="teams" element={<TeamsPage />} />
                <Route path="settings" element={<SettingsPage />} />
              </Route>
            </Routes>
          </BrowserRouter>
        </AuthGate>
      </QueryClientProvider>
    </ThemeProvider>
  )
}
