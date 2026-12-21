// features/dashboard/mocks.ts — sahibi Yusuf
// VITE_USE_MOCKS=true iken api.ts'in döndüreceği sahte veriler. Ek D ID'lerini kullan (Ek E.3).
import type { AdminDashboard, BuyerDashboard, DealRow, SellerDashboard } from './types';

const deals: DealRow[] = [
  { agreementId: 3001, listingId: 1006, listingTitle: 'Ø16 B500C Bornova', counterpartyName: 'Alıcı İnşaat Ltd.', quantityTon: 5, totalAmountTry: 105000, commissionAmountTry: 3150, status: 'COMPLETED', createdAt: '2026-12-10T10:00:00+03:00' },
  { agreementId: 3002, listingId: 1008, listingTitle: 'Ø12 B420C Karşıyaka', counterpartyName: 'Yapı Market A.Ş.', quantityTon: 4, totalAmountTry: 80000, commissionAmountTry: 2400, status: 'DELIVERY_SCHEDULED', createdAt: '2026-12-14T09:30:00+03:00' },
];

export const mockSellerDashboard: SellerDashboard = {
  activeListings: 4, totalTon: 42.5, reservedTon: 7, soldTon: 9,
  pendingReservations: 2, completedDeals: 3, completedRevenueTry: 286000, paidCommissionTry: 8580,
  recentDeals: deals,
};

export const mockBuyerDashboard: BuyerDashboard = {
  activeReservations: 2, ongoingDeals: 1, completedPurchases: 2, completedTon: 9, completedSpendTry: 190000,
  savedSearches: 3, unreadNotifications: 2,
  recentDeals: deals,
};

const months = ['2026-01', '2026-02', '2026-03', '2026-04', '2026-05', '2026-06', '2026-07', '2026-08', '2026-09', '2026-10', '2026-11', '2026-12'];
export const mockAdminDashboard: AdminDashboard = {
  userCount: 6, companyCount: 5,
  listingsByStatus: { DRAFT: 2, AVAILABLE: 6, RESERVED: 2, SOLD: 3, WITHDRAWN: 1 },
  gmvTry: 1260000, commissionFinalTry: 31500, commissionEstimatedTry: 12400, avgHoursToFirstReservation: 31.5,
  monthly: months.map((month, i) => ({ month, dealCount: (i * 3) % 7, volumeTry: ((i * 3) % 7) * 95000, commissionTry: ((i * 3) % 7) * 2850 })),
  cityDistribution: [
    { city: 'İzmir', listingCount: 6, totalTon: 70 }, { city: 'İstanbul', listingCount: 4, totalTon: 52 },
    { city: 'Ankara', listingCount: 3, totalTon: 30 }, { city: 'Manisa', listingCount: 2, totalTon: 14 },
  ],
  diameterDemand: [
    { diameterMm: 16, reservationCount: 7, reservedTon: 38 }, { diameterMm: 12, reservationCount: 5, reservedTon: 22 },
    { diameterMm: 20, reservationCount: 3, reservedTon: 19 },
  ],
};
