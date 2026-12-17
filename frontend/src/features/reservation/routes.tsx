import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { IncomingReservationsPage } from './pages/IncomingReservationsPage';
import { MyReservationsPage } from './pages/MyReservationsPage';

// features/reservation/routes.tsx — sahibi Emircan.
export const reservationRoutes: RouteObject[] = [
  {
    path: '/my/reservations',
    element: (
      <ProtectedRoute roles={['BUYER']}>
        <MyReservationsPage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/my/incoming-reservations',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <IncomingReservationsPage />
      </ProtectedRoute>
    ),
  },
];
