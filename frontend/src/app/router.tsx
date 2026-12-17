import { createBrowserRouter } from 'react-router-dom';
import { Layout } from './Layout';
import { NotFoundPage } from './NotFoundPage';
import { homeRoutes } from '../features/home/routes';
import { authRoutes } from '../features/auth/routes';
import { adminUsersRoutes } from '../features/admin-users/routes';
import { listingRoutes } from '../features/listing/routes';
import { searchRoutes } from '../features/search/routes';
import { notificationRoutes } from '../features/notification/routes';
import { reservationRoutes } from '../features/reservation/routes';
import { agreementRoutes } from '../features/agreement/routes';
import { commissionRoutes } from '../features/commission/routes';
import { dashboardRoutes } from '../features/dashboard/routes';

/** Tüm feature route'ları burada birleşir; her feature kendi routes.tsx dosyasını yönetir. */
export const router = createBrowserRouter([
  {
    element: <Layout />,
    children: [
      ...homeRoutes,
      ...authRoutes,
      ...adminUsersRoutes,
      ...listingRoutes,
      ...searchRoutes,
      ...notificationRoutes,
      ...reservationRoutes,
      ...agreementRoutes,
      ...commissionRoutes,
      ...dashboardRoutes,
      { path: '*', element: <NotFoundPage /> },
    ],
  },
]);
