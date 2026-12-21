import { apiClient } from '../../shared/api/client';
import { USE_MOCKS, mockResponse } from '../../shared/api/mockMode';
import { MOCK_AGREEMENTS } from './mocks';
import type {
  AgreementResponse,
  AgreementStatus,
  ProposeAgreementRequest,
  RecordDeliveryRequest,
  ReservationDetail,
  ScheduleDeliveryRequest,
  StoredFileInfo,
} from './types';

export async function fetchReservationForAgreement(reservationId: number): Promise<ReservationDetail> {
  const { data } = await apiClient.get<ReservationDetail>(`/reservations/${reservationId}`);
  return data;
}

export async function proposeAgreement(
  reservationId: number,
  payload: ProposeAgreementRequest,
): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(
    `/reservations/${reservationId}/agreement`,
    payload,
  );
  return data;
}

export async function fetchAgreementById(id: number): Promise<AgreementResponse> {
  if (USE_MOCKS) {
    const found = MOCK_AGREEMENTS.find((a) => a.id === id) ?? MOCK_AGREEMENTS[0];
    return mockResponse(found);
  }
  const { data } = await apiClient.get<AgreementResponse>(`/agreements/${id}`);
  return data;
}

export async function fetchMyAgreements(
  role?: 'SELLER' | 'BUYER',
  status?: AgreementStatus,
): Promise<AgreementResponse[]> {
  if (USE_MOCKS) return mockResponse(MOCK_AGREEMENTS);
  const { data } = await apiClient.get<AgreementResponse[]>('/agreements/mine', {
    params: {
      ...(role ? { role } : {}),
      ...(status ? { status } : {}),
    },
  });
  return data;
}

export async function confirmAgreement(id: number): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(`/agreements/${id}/confirm`);
  return data;
}

export async function scheduleAgreementDelivery(
  id: number,
  payload: ScheduleDeliveryRequest,
): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(
    `/agreements/${id}/schedule-delivery`,
    payload,
  );
  return data;
}

export async function uploadProofFile(file: File): Promise<StoredFileInfo> {
  const formData = new FormData();
  formData.append('file', file);
  const { data } = await apiClient.post<StoredFileInfo>('/files', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
}

export async function recordAgreementDelivery(
  id: number,
  payload: RecordDeliveryRequest,
): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(`/agreements/${id}/deliver`, payload);
  return data;
}

export async function completeAgreement(id: number): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(`/agreements/${id}/complete`);
  return data;
}

export async function cancelAgreement(id: number, reason: string): Promise<AgreementResponse> {
  const { data } = await apiClient.post<AgreementResponse>(`/agreements/${id}/cancel`, { reason });
  return data;
}
