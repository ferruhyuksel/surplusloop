import type { RouteObject } from 'react-router-dom';
import { HomePage } from './pages/HomePage';
// features/home/routes.tsx — sahibi Yusuf. PlaceholderPage'leri gerçek sayfalarla değiştir.
export const homeRoutes: RouteObject[] = [
  { index: true, element: <HomePage /> },
];
