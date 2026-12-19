// features/search/api.ts — sahibi Polat
// Bu modülün TÜM API çağrıları burada (Bölüm 11.7).
import { apiClient } from '../../shared/api/client';
import { mockResponse, USE_MOCKS } from '../../shared/api/mockMode';
import type { ListingSummary, PageResponse } from '../../shared/contracts';
import { MOCK_SAVED_SEARCHES, mockSearch } from './mocks';
import type { SavedSearch, SavedSearchPayload, SearchFilters } from './types';

export const PAGE_SIZE = 12;

/** Filtreleri API sorgu parametrelerine çevirir (tekrarlı parametre: diameterMm=16&diameterMm=20). */
export function toQuery(f: SearchFilters): URLSearchParams {
  const p = new URLSearchParams();
  if (f.q.trim()) p.set('q', f.q.trim());
  f.diameterMm.forEach((d) => p.append('diameterMm', String(d)));
  if (f.steelGrade) p.set('steelGrade', f.steelGrade);
  f.condition.forEach((c) => p.append('condition', c));
  if (f.lengthType) p.set('lengthType', f.lengthType);
  if (f.city.trim()) p.set('city', f.city.trim());
  if (f.minAvailableTon) p.set('minAvailableTon', f.minAvailableTon);
  if (f.maxUnitPrice) p.set('maxUnitPrice', f.maxUnitPrice);
  if (f.hasMillCertificate) p.set('hasMillCertificate', 'true');
  p.set('sort', f.sort);
  p.set('page', String(f.page));
  p.set('size', String(PAGE_SIZE));
  return p;
}

export async function searchListings(filters: SearchFilters): Promise<PageResponse<ListingSummary>> {
  if (USE_MOCKS) return mockResponse(mockSearch(filters));
  return (await apiClient.get<PageResponse<ListingSummary>>('/search/listings', { params: toQuery(filters) })).data;
}

export async function fetchSavedSearches(): Promise<SavedSearch[]> {
  if (USE_MOCKS) return mockResponse(MOCK_SAVED_SEARCHES);
  return (await apiClient.get<SavedSearch[]>('/saved-searches')).data;
}

export async function createSavedSearch(payload: SavedSearchPayload): Promise<SavedSearch> {
  if (USE_MOCKS) {
    return mockResponse({ ...MOCK_SAVED_SEARCHES[0], id: Date.now(), name: payload.name });
  }
  return (await apiClient.post<SavedSearch>('/saved-searches', payload)).data;
}

export async function patchSavedSearch(id: number, patch: { name?: string; active?: boolean }): Promise<SavedSearch> {
  if (USE_MOCKS) return mockResponse({ ...MOCK_SAVED_SEARCHES[0], id, ...patch });
  return (await apiClient.patch<SavedSearch>(`/saved-searches/${id}`, patch)).data;
}

export async function deleteSavedSearch(id: number): Promise<void> {
  if (USE_MOCKS) return mockResponse(undefined);
  await apiClient.delete(`/saved-searches/${id}`);
}
