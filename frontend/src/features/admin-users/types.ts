// features/admin-users/types.ts — sahibi Ferruh
import type { Role } from '../../shared/contracts';
import type { UserStatus } from '../auth/types';

export interface AdminUser {
  id: number;
  fullName: string;
  email: string;
  companyName: string | null;
  city: string | null;
  roles: Role[];
  status: UserStatus;
  createdAt: string;
}
