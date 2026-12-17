import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/notification/routes.tsx — sahibi Polat. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const notificationRoutes: RouteObject[] = [
  {
    path: '/notifications',
    element: (
      <ProtectedRoute>
        <PlaceholderPage title="Bildirimler" owner="Polat" />
      </ProtectedRoute>
    ),
  },
];
