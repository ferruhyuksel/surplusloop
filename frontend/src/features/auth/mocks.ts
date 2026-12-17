// features/auth/mocks.ts — sahibi Ferruh. Ek D.1 kullanıcıları (şifre Demo1234).
import { DEV_USERS } from '../../shared/auth/devUsers';
import type { UserProfile } from './types';

export const MOCK_PASSWORD = 'Demo1234';

export const MOCK_PROFILES: UserProfile[] = DEV_USERS.map((u) => ({
  ...u,
  status: 'ACTIVE',
  company: u.companyName
    ? { id: u.id - 1, name: u.companyName, taxNumber: String(u.id - 1).repeat(10), city: 'İzmir', phone: '02320000000', companyType: 'CONTRACTOR' }
    : null,
}));
