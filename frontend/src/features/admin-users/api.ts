// features/admin-users/api.ts — sahibi Ferruh
import { apiClient } from '../../shared/api/client';
import { mockResponse, USE_MOCKS } from '../../shared/api/mockMode';
import type { PageResponse } from '../../shared/contracts';
import type { UserStatus } from '../auth/types';
import { MOCK_ADMIN_USERS } from './mocks';
import type { AdminUser } from './types';

export async function searchUsers(params: { q: string; page: number; size: number }): Promise<PageResponse<AdminUser>> {
  if (USE_MOCKS) {
    const q = params.q.toLocaleLowerCase('tr');
    const content = MOCK_ADMIN_USERS.filter((u) =>
      [u.email, u.fullName, u.companyName ?? ''].some((v) => v.toLocaleLowerCase('tr').includes(q)));
    return mockResponse({ content, page: 0, size: params.size, totalElements: content.length, totalPages: 1 });
  }
  const { data } = await apiClient.get<PageResponse<AdminUser>>('/admin/users', {
    params: { q: params.q || undefined, page: params.page, size: params.size },
  });
  return data;
}

export async function changeUserStatus(id: number, status: UserStatus): Promise<AdminUser> {
  if (USE_MOCKS) {
    const user = MOCK_ADMIN_USERS.find((u) => u.id === id)!;
    user.status = status;
    return mockResponse({ ...user });
  }
  return (await apiClient.patch<AdminUser>(`/admin/users/${id}/status`, { status })).data;
}
