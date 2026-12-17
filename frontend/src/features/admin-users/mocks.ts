// features/admin-users/mocks.ts — sahibi Ferruh (Ek D.1)
import { DEV_USERS } from '../../shared/auth/devUsers';
import type { AdminUser } from './types';

export const MOCK_ADMIN_USERS: AdminUser[] = DEV_USERS.map((u) => ({
  id: u.id, fullName: u.fullName, email: u.email, companyName: u.companyName, city: null,
  roles: u.roles, status: 'ACTIVE', createdAt: '2026-12-01T09:00:00Z',
}));
