import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { AdminCommissionPage } from './pages/AdminCommissionPage';

export const commissionRoutes: RouteObject[] = [
  {
    path: '/admin/commission',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <AdminCommissionPage />
      </ProtectedRoute>
    ),
  },
];
