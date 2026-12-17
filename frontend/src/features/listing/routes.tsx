import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../shared/auth/ProtectedRoute';
import { ListingDetailPage } from './pages/ListingDetailPage';
import { ListingFormPage } from './pages/ListingFormPage';
import { MyListingsPage } from './pages/MyListingsPage';

export const listingRoutes: RouteObject[] = [
  {
    path: '/listings/new',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <ListingFormPage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/listings/:id/edit',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <ListingFormPage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/listings/:id',
    element: <ListingDetailPage />,
  },
  {
    path: '/my/listings',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <MyListingsPage />
      </ProtectedRoute>
    ),
  },
];
