import { apiClient } from '../../shared/api/client';
import { USE_MOCKS, mockResponse } from '../../shared/api/mockMode';
import {
  MOCK_COMMISSION_OVERVIEW,
  MOCK_COMMISSION_RECORDS,
  mockCommissionPreview,
} from './mocks';
import type {
  CommissionConfigOverviewResponse,
  CommissionConfigResponse,
  CommissionRecordResponse,
  CommissionRecordStatus,
  CommissionResult,
  CreateCommissionConfigRequest,
} from './types';

export async function fetchCommissionPreview(amount: number): Promise<CommissionResult> {
  if (USE_MOCKS) return mockResponse(mockCommissionPreview(amount));
  const { data } = await apiClient.get<CommissionResult>('/commission/preview', {
    params: { amount },
  });
  return data;
}

export async function fetchCommissionConfigOverview(): Promise<CommissionConfigOverviewResponse> {
  if (USE_MOCKS) return mockResponse(MOCK_COMMISSION_OVERVIEW);
  const { data } = await apiClient.get<CommissionConfigOverviewResponse>('/admin/commission-config');
  return data;
}

export async function createCommissionConfig(
  payload: CreateCommissionConfigRequest,
): Promise<CommissionConfigResponse> {
  const { data } = await apiClient.post<CommissionConfigResponse>('/admin/commission-config', payload);
  return data;
}

export async function fetchCommissionRecords(
  status?: CommissionRecordStatus,
): Promise<CommissionRecordResponse[]> {
  if (USE_MOCKS) return mockResponse(MOCK_COMMISSION_RECORDS);
  const { data } = await apiClient.get<CommissionRecordResponse[]>('/admin/commissions', {
    params: status ? { status } : undefined,
  });
  return data;
}
