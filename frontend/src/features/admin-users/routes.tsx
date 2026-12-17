import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/admin-users/routes.tsx — sahibi Ferruh. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const adminUsersRoutes: RouteObject[] = [
  {
    path: '/admin/users',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <PlaceholderPage title="Kullanıcı yönetimi" owner="Ferruh" />
      </ProtectedRoute>
    ),
  },
];
