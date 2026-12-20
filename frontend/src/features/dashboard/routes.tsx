import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { AdminDashboardPage } from './pages/AdminDashboardPage';
import { DashboardPage } from './pages/DashboardPage';
// features/dashboard/routes.tsx — sahibi Yusuf.
export const dashboardRoutes: RouteObject[] = [
  {
    path: '/dashboard',
    element: (
      <ProtectedRoute>
        <DashboardPage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/admin/dashboard',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <AdminDashboardPage />
      </ProtectedRoute>
    ),
  },
];
