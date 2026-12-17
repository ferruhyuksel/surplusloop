import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/commission/routes.tsx — sahibi Furkan. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const commissionRoutes: RouteObject[] = [
  {
    path: '/admin/commission',
    element: (
      <ProtectedRoute roles={['ADMIN']}>
        <PlaceholderPage title="Komisyon ayarları" owner="Furkan" />
      </ProtectedRoute>
    ),
  },
];
