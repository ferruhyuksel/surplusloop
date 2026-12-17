import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/agreement/routes.tsx — sahibi Furkan. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const agreementRoutes: RouteObject[] = [
  {
    path: '/agreements/new',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <PlaceholderPage title="Anlaşma önerisi" owner="Furkan" />
      </ProtectedRoute>
    ),
  },
  {
    path: '/agreements/:id',
    element: (
      <ProtectedRoute>
        <PlaceholderPage title="Anlaşma detayı" owner="Furkan" />
      </ProtectedRoute>
    ),
  },
  {
    path: '/my/transactions',
    element: (
      <ProtectedRoute>
        <PlaceholderPage title="İşlemlerim" owner="Furkan" />
      </ProtectedRoute>
    ),
  },
];
