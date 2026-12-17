import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { AdminUsersPage } from './pages/AdminUsersPage';

// features/admin-users/routes.tsx — sahibi Ferruh
export const adminUsersRoutes: RouteObject[] = [
  {
    path: '/admin/users',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <AdminUsersPage />
      </ProtectedRoute>
    ),
  },
];
