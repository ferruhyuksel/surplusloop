// features/dashboard/api.ts — sahibi Yusuf
import { apiClient } from '../../shared/api/client';
import { USE_MOCKS, mockResponse } from '../../shared/api/mockMode';
import { mockAdminDashboard, mockBuyerDashboard, mockSellerDashboard } from './mocks';
import type { AdminDashboard, BuyerDashboard, SellerDashboard } from './types';

export async function getSellerDashboard(): Promise<SellerDashboard> {
  if (USE_MOCKS) return mockResponse(mockSellerDashboard);
  return (await apiClient.get<SellerDashboard>('/dashboard/seller')).data;
}

export async function getBuyerDashboard(): Promise<BuyerDashboard> {
  if (USE_MOCKS) return mockResponse(mockBuyerDashboard);
  return (await apiClient.get<BuyerDashboard>('/dashboard/buyer')).data;
}

export async function getAdminDashboard(): Promise<AdminDashboard> {
  if (USE_MOCKS) return mockResponse(mockAdminDashboard);
  return (await apiClient.get<AdminDashboard>('/admin/dashboard')).data;
}

/** CSV'yi Authorization/dev header'larıyla çekip tarayıcıya indirtir (düz <a href> header gönderemez). */
export async function downloadTransactionsCsv(from?: string, to?: string): Promise<void> {
  const blob: Blob = USE_MOCKS
    ? new Blob(['\uFEFFAnlaşma No;Durum\r\n3001;COMPLETED\r\n'], { type: 'text/csv;charset=UTF-8' })
    : (await apiClient.get<Blob>('/admin/reports/transactions.csv', {
        params: { from: from || undefined, to: to || undefined },
        responseType: 'blob',
      })).data;
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'surplusloop-islemler.csv';
  a.click();
  URL.revokeObjectURL(url);
}
