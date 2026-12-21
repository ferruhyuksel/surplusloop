import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { NotificationsPage } from './pages/NotificationsPage';

// features/notification/routes.tsx — sahibi Polat.
export const notificationRoutes: RouteObject[] = [
  {
    path: '/notifications',
    element: (
      <ProtectedRoute>
        <NotificationsPage />
      </ProtectedRoute>
    ),
  },
];
