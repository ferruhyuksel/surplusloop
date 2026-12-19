// features/notification/mocks.ts — sahibi Polat
// VITE_USE_MOCKS=true iken api.ts'in döndüreceği sahte veriler (Ek D.5 ID'leri).
import type { AppNotification } from './types';

export const MOCK_NOTIFICATIONS: AppNotification[] = [
  { id: 5001, type: 'RESERVATION_CREATED', title: 'Yeni rezervasyon talebi', message: 'İlanınız için 3 ton rezervasyon talebi geldi.', link: '/my/incoming-reservations', read: false, createdAt: '2026-12-16T09:00:00Z' },
  { id: 5002, type: 'RESERVATION_ACCEPTED', title: 'Rezervasyonunuz kabul edildi', message: 'Satıcı rezervasyon talebinizi kabul etti. Anlaşma önerisini bekleyin.', link: '/my/reservations', read: true, createdAt: '2026-12-17T09:00:00Z' },
  { id: 5003, type: 'TRANSACTION_COMPLETED', title: 'İşlem tamamlandı', message: 'Satış işlemi başarıyla tamamlandı.', link: '/agreements/3001', read: false, createdAt: '2026-12-17T12:00:00Z' },
];
