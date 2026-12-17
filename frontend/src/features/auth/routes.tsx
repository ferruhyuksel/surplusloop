import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { PlaceholderPage } from '../../shared/components/PlaceholderPage';
// features/auth/routes.tsx — sahibi Ferruh. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const authRoutes: RouteObject[] = [
  { path: '/login', element: <PlaceholderPage title="Giriş" owner="Ferruh" /> },
  { path: '/register', element: <PlaceholderPage title="Kayıt ol" owner="Ferruh" /> },
  {
    path: '/profile',
    element: (
      <ProtectedRoute>
        <PlaceholderPage title="Profil" owner="Ferruh" />
      </ProtectedRoute>
    ),
  },
];
