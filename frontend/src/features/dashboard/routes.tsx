import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/dashboard/routes.tsx — sahibi Yusuf. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const dashboardRoutes: RouteObject[] = [
  {
    path: '/dashboard',
    element: (
      <ProtectedRoute>
        <PlaceholderPage title="Panom" owner="Yusuf" />
      </ProtectedRoute>
    ),
  },
  {
    path: '/admin/dashboard',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <PlaceholderPage title="Platform panosu" owner="Yusuf" />
      </ProtectedRoute>
    ),
  },
];
