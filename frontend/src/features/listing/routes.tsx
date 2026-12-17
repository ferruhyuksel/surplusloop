import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/listing/routes.tsx — sahibi Seyyidziya. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const listingRoutes: RouteObject[] = [
  {
    path: '/listings/new',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <PlaceholderPage title="Yeni ilan" owner="Seyyidziya" />
      </ProtectedRoute>
    ),
  },
  {
    path: '/listings/:id/edit',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <PlaceholderPage title="İlanı düzenle" owner="Seyyidziya" />
      </ProtectedRoute>
    ),
  },
  { path: '/listings/:id', element: <PlaceholderPage title="İlan detayı" owner="Seyyidziya" /> },
  {
    path: '/my/listings',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <PlaceholderPage title="İlanlarım" owner="Seyyidziya" />
      </ProtectedRoute>
    ),
  },
];
