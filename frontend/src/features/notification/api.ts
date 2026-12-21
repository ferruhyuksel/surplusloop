// features/notification/api.ts — sahibi Polat
// Bu modülün TÜM API çağrıları burada (Bölüm 11.7).
import { apiClient } from '../../shared/api/client';
import { mockResponse, USE_MOCKS } from '../../shared/api/mockMode';
import type { PageResponse } from '../../shared/contracts';
import { MOCK_NOTIFICATIONS } from './mocks';
import type { AppNotification } from './types';

export async function fetchNotifications(params: { unreadOnly?: boolean; page?: number; size?: number }): Promise<PageResponse<AppNotification>> {
  if (USE_MOCKS) {
    const content = params.unreadOnly ? MOCK_NOTIFICATIONS.filter((n) => !n.read) : MOCK_NOTIFICATIONS;
    return mockResponse({ content, page: 0, size: params.size ?? 20, totalElements: content.length, totalPages: 1 });
  }
  return (await apiClient.get<PageResponse<AppNotification>>('/notifications', { params })).data;
}

export async function fetchUnreadCount(): Promise<number> {
  if (USE_MOCKS) return mockResponse(MOCK_NOTIFICATIONS.filter((n) => !n.read).length);
  return (await apiClient.get<{ count: number }>('/notifications/unread-count')).data.count;
}

export async function markNotificationRead(id: number): Promise<AppNotification> {
  if (USE_MOCKS) return mockResponse({ ...MOCK_NOTIFICATIONS[0], id, read: true });
  return (await apiClient.patch<AppNotification>(`/notifications/${id}/read`)).data;
}

export async function markAllNotificationsRead(): Promise<number> {
  if (USE_MOCKS) return mockResponse(MOCK_NOTIFICATIONS.length);
  return (await apiClient.patch<{ updated: number }>('/notifications/read-all')).data.updated;
}
