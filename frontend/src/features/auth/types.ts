// features/auth/types.ts — sahibi Ferruh
import type { CurrentUser, Role } from '../../shared/contracts';

export type CompanyType = 'CONTRACTOR' | 'SUPPLIER' | 'OTHER';
export type UserStatus = 'ACTIVE' | 'SUSPENDED';

export interface Company {
  id: number;
  name: string;
  taxNumber: string;
  city: string;
  phone: string;
  companyType: CompanyType;
}

/** GET /api/users/me — CurrentUser'ın genişletilmiş hali. */
export interface UserProfile extends CurrentUser {
  status: UserStatus;
  company: Company | null;
}

export interface AuthResponse {
  token: string;
  expiresInSeconds: number;
  user: UserProfile;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  email: string;
  password: string;
  fullName: string;
  roles: Exclude<Role, 'ADMIN'>[];
  company: Omit<Company, 'id'>;
}

export interface UpdateProfilePayload {
  fullName: string;
  company?: Omit<Company, 'id' | 'taxNumber'>;
}

export interface ChangePasswordPayload {
  currentPassword: string;
  newPassword: string;
}

export const COMPANY_TYPE_LABELS: Record<CompanyType, string> = {
  CONTRACTOR: 'Müteahhit',
  SUPPLIER: 'Tedarikçi',
  OTHER: 'Diğer',
};
