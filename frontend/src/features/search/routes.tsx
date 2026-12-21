import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { SavedSearchesPage } from './pages/SavedSearchesPage';
import { SearchPage } from './pages/SearchPage';

// features/search/routes.tsx — sahibi Polat.
export const searchRoutes: RouteObject[] = [
  { path: '/search', element: <SearchPage /> },
  {
    path: '/my/saved-searches',
    element: (
      <ProtectedRoute roles={['BUYER']}>
        <SavedSearchesPage />
      </ProtectedRoute>
    ),
  },
];
