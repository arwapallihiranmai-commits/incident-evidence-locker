import { Navigate, Route, Routes } from 'react-router-dom'
import AppLayout from './components/AppLayout'
import ProtectedRoute from './components/ProtectedRoute'
import { useAuth } from './context/AuthContext'
import DashboardPage from './pages/DashboardPage'
import IncidentDetailPage from './pages/IncidentDetailPage'
import IncidentFormPage from './pages/IncidentFormPage'
import IncidentsPage from './pages/IncidentsPage'
import LoginPage from './pages/LoginPage'

function ProtectedApp({ children }) {
  return (
    <ProtectedRoute>
      <AppLayout>{children}</AppLayout>
    </ProtectedRoute>
  )
}

function PublicApp({ children }) {
  return children
}

export default function App() {
  const { isAuthenticated } = useAuth()

  return (
    <Routes>
      <Route path="/" element={<Navigate to={isAuthenticated ? '/dashboard' : '/login'} replace />} />
      <Route path="/login" element={<PublicApp><LoginPage /></PublicApp>} />
      <Route path="/dashboard" element={<ProtectedApp><DashboardPage /></ProtectedApp>} />
      <Route path="/incidents" element={<ProtectedApp><IncidentsPage /></ProtectedApp>} />
      <Route path="/incidents/new" element={<ProtectedApp><IncidentFormPage mode="create" /></ProtectedApp>} />
      <Route path="/incidents/:id" element={<ProtectedApp><IncidentDetailPage /></ProtectedApp>} />
      <Route path="/incidents/:id/edit" element={<ProtectedApp><IncidentFormPage mode="edit" /></ProtectedApp>} />
      <Route path="*" element={<Navigate to={isAuthenticated ? '/dashboard' : '/login'} replace />} />
    </Routes>
  )
}
