// features/home/api.ts — sahibi Yusuf
import { apiClient } from '../../shared/api/client';
import { USE_MOCKS, mockResponse } from '../../shared/api/mockMode';
import type { ListingSummary } from '../../shared/contracts';
import { mockLatestListings } from './mocks';

export async function getLatestListings(limit = 6): Promise<ListingSummary[]> {
  if (USE_MOCKS) return mockResponse(mockLatestListings.slice(0, limit));
  return (await apiClient.get<ListingSummary[]>('/listings/latest', { params: { limit } })).data;
}
