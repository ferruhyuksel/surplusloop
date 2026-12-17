import { apiClient } from './client';
import { mockResponse, USE_MOCKS } from './mockMode';

/** GET /api/audit/{entityType}/{entityId} — StatusTimeline (shared) tarafından kullanılır. */
export type AuditEntityType = 'LISTING' | 'RESERVATION' | 'AGREEMENT';

export interface StatusHistoryEntry {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  actorUserId: number | null;
  actorName: string;
  note: string | null;
  occurredAt: string;
}

const MOCK_HISTORY: StatusHistoryEntry[] = [
  { id: 1, fromStatus: null, toStatus: 'PROPOSED', actorUserId: 3, actorName: 'Mehmet Ege', note: null, occurredAt: '2026-12-10T09:00:00Z' },
  { id: 2, fromStatus: 'PROPOSED', toStatus: 'AGREED', actorUserId: 4, actorName: 'Ayşe Kaya', note: null, occurredAt: '2026-12-10T12:30:00Z' },
  { id: 3, fromStatus: 'AGREED', toStatus: 'DELIVERY_SCHEDULED', actorUserId: 3, actorName: 'Mehmet Ege', note: null, occurredAt: '2026-12-11T08:15:00Z' },
];

export async function fetchStatusHistory(entityType: AuditEntityType, entityId: number): Promise<StatusHistoryEntry[]> {
  if (USE_MOCKS) return mockResponse(MOCK_HISTORY);
  const { data } = await apiClient.get<StatusHistoryEntry[]>(`/audit/${entityType}/${entityId}`);
  return data;
}
