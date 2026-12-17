import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/reservation/routes.tsx — sahibi Emircan. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const reservationRoutes: RouteObject[] = [
  {
    path: '/my/reservations',
    element: (
      <ProtectedRoute roles={['BUYER']}>
        <PlaceholderPage title="Rezervasyonlarım" owner="Emircan" />
      </ProtectedRoute>
    ),
  },
  {
    path: '/my/incoming-reservations',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <PlaceholderPage title="Gelen rezervasyonlar" owner="Emircan" />
      </ProtectedRoute>
    ),
  },
];
