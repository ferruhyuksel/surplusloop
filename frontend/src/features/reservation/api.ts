// features/reservation/api.ts — sahibi Emircan
// Bu modülün TÜM API çağrıları burada (Bölüm 11.7).
// AI-assisted: docs/ai-log/emircan.md#AI-emircan-03
import dayjs from 'dayjs';
import { apiClient } from '../../shared/api/client';
import { mockResponse, USE_MOCKS } from '../../shared/api/mockMode';
import type { PageResponse, StockSnapshot } from '../../shared/contracts';
import { MOCK_RESERVATIONS, MOCK_STOCKS } from './mocks';
import type {
  CreateReservationPayload,
  DecisionReasonPayload,
  ReservationResponse,
  ReservationStatus,
} from './types';

function toMockPage(items: ReservationResponse[], page = 0, size = 20): PageResponse<ReservationResponse> {
  const start = page * size;
  const content = items.slice(start, start + size);
  return {
    content,
    page,
    size,
    totalElements: items.length,
    totalPages: Math.max(1, Math.ceil(items.length / size)),
  };
}

export async function fetchStock(listingId: number): Promise<StockSnapshot> {
  if (USE_MOCKS) {
    const mock = MOCK_STOCKS[listingId] ?? {
      listingId,
      totalTon: 10,
      reservedTon: 0,
      soldTon: 0,
      availableTon: 10,
    };
    return mockResponse(mock);
  }
  const { data } = await apiClient.get<StockSnapshot>(`/stocks/${listingId}`);
  return data;
}

export async function createReservation(
  listingId: number,
  payload: CreateReservationPayload,
): Promise<ReservationResponse> {
  if (USE_MOCKS) {
    const now = dayjs();
    const created: ReservationResponse = {
      id: Math.floor(Math.random() * 1000) + 3000,
      listingId,
      listingTitle: `İlan #${listingId}`,
      diameterMm: 16,
      steelGrade: 'B500C',
      city: 'İzmir',
      district: 'Bornova',
      buyerId: 4,
      buyerName: 'Ayşe Kaya',
      buyerCompanyName: 'Kaya Yapı',
      sellerId: 2,
      sellerName: 'Ahmet Yıldız',
      sellerCompanyName: 'Yıldız İnşaat',
      quantityTon: payload.quantityTon,
      unitPriceSnapshot: 21500,
      totalAmountTry: Number((payload.quantityTon * 21500).toFixed(2)),
      buyerNote: payload.buyerNote ?? null,
      status: 'PENDING',
      expiresAt: now.add(24, 'hour').toISOString(),
      decidedAt: null,
      decisionReason: null,
      createdAt: now.toISOString(),
      updatedAt: now.toISOString(),
      allowedActions: ['CANCEL'],
    };
    return mockResponse(created);
  }
  const { data } = await apiClient.post<ReservationResponse>(
    `/listings/${listingId}/reservations`,
    payload,
  );
  return data;
}

export async function fetchMyReservations(params?: {
  status?: ReservationStatus;
  page?: number;
  size?: number;
}): Promise<PageResponse<ReservationResponse>> {
  if (USE_MOCKS) {
    const filtered = params?.status
      ? MOCK_RESERVATIONS.filter((r) => r.status === params.status)
      : MOCK_RESERVATIONS;
    return mockResponse(toMockPage(filtered, params?.page ?? 0, params?.size ?? 20));
  }
  const { data } = await apiClient.get<PageResponse<ReservationResponse>>('/reservations/mine', {
    params: {
      ...(params?.status ? { status: params.status } : {}),
      page: params?.page ?? 0,
      size: params?.size ?? 20,
    },
  });
  return data;
}

export async function fetchIncomingReservations(params?: {
  status?: ReservationStatus;
  listingId?: number;
  page?: number;
  size?: number;
}): Promise<PageResponse<ReservationResponse>> {
  if (USE_MOCKS) {
    let filtered = MOCK_RESERVATIONS;
    if (params?.status) {
      filtered = filtered.filter((r) => r.status === params.status);
    }
    if (params?.listingId) {
      filtered = filtered.filter((r) => r.listingId === params.listingId);
    }
    return mockResponse(toMockPage(filtered, params?.page ?? 0, params?.size ?? 20));
  }
  const { data } = await apiClient.get<PageResponse<ReservationResponse>>('/reservations/incoming', {
    params: {
      ...(params?.status ? { status: params.status } : {}),
      ...(params?.listingId ? { listingId: params.listingId } : {}),
      page: params?.page ?? 0,
      size: params?.size ?? 20,
    },
  });
  return data;
}

export async function fetchReservation(id: number): Promise<ReservationResponse> {
  if (USE_MOCKS) {
    const found = MOCK_RESERVATIONS.find((r) => r.id === id) ?? MOCK_RESERVATIONS[0];
    return mockResponse(found);
  }
  const { data } = await apiClient.get<ReservationResponse>(`/reservations/${id}`);
  return data;
}

export async function acceptReservation(id: number): Promise<ReservationResponse> {
  if (USE_MOCKS) {
    const base = MOCK_RESERVATIONS.find((r) => r.id === id) ?? MOCK_RESERVATIONS[0];
    return mockResponse({
      ...base,
      status: 'ACCEPTED',
      expiresAt: dayjs().add(72, 'hour').toISOString(),
      allowedActions: ['CREATE_AGREEMENT', 'CANCEL'],
    });
  }
  const { data } = await apiClient.post<ReservationResponse>(`/reservations/${id}/accept`);
  return data;
}

export async function rejectReservation(
  id: number,
  payload: DecisionReasonPayload,
): Promise<ReservationResponse> {
  if (USE_MOCKS) {
    const base = MOCK_RESERVATIONS.find((r) => r.id === id) ?? MOCK_RESERVATIONS[0];
    return mockResponse({
      ...base,
      status: 'REJECTED',
      decisionReason: payload.reason,
      expiresAt: null,
      allowedActions: [],
    });
  }
  const { data } = await apiClient.post<ReservationResponse>(`/reservations/${id}/reject`, payload);
  return data;
}

export async function cancelReservation(
  id: number,
  payload: DecisionReasonPayload,
): Promise<ReservationResponse> {
  if (USE_MOCKS) {
    const base = MOCK_RESERVATIONS.find((r) => r.id === id) ?? MOCK_RESERVATIONS[0];
    return mockResponse({
      ...base,
      status: 'CANCELLED',
      decisionReason: payload.reason,
      expiresAt: null,
      allowedActions: [],
    });
  }
  const { data } = await apiClient.post<ReservationResponse>(`/reservations/${id}/cancel`, payload);
  return data;
}
