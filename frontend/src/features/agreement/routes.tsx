import type { RouteObject } from 'react-router-dom';
import { ProtectedRoute } from '../../app/ProtectedRoute';
import { AgreementDetailPage } from './pages/AgreementDetailPage';
import { AgreementProposePage } from './pages/AgreementProposePage';
import { MyTransactionsPage } from './pages/MyTransactionsPage';

export const agreementRoutes: RouteObject[] = [
  {
    path: '/agreements/new',
    element: (
      <ProtectedRoute roles={['SELLER']}>
        <AgreementProposePage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/agreements/:id',
    element: (
      <ProtectedRoute>
        <AgreementDetailPage />
      </ProtectedRoute>
    ),
  },
  {
    path: '/my/transactions',
    element: (
      <ProtectedRoute>
        <MyTransactionsPage />
      </ProtectedRoute>
    ),
  },
];
