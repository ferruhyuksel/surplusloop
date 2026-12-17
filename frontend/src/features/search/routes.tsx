import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/search/routes.tsx — sahibi Polat. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const searchRoutes: RouteObject[] = [
  { path: '/search', element: <PlaceholderPage title="Arama" owner="Polat" /> },
  {
    path: '/my/saved-searches',
    element: (
      <ProtectedRoute roles={['BUYER']}>
        <PlaceholderPage title="Kayıtlı aramalar" owner="Polat" />
      </ProtectedRoute>
    ),
  },
];
