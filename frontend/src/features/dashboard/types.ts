// features/dashboard/types.ts — sahibi Yusuf
// Sadece bu modüle özel tipler. Ortak tipler: src/shared/contracts.ts (Ek E.1).
export interface DealRow {
  agreementId: number; listingId: number; listingTitle: string; counterpartyName: string;
  quantityTon: number; totalAmountTry: number; commissionAmountTry: number | null;
  status: string; createdAt: string;
}

export interface SellerDashboard {
  activeListings: number; totalTon: number; reservedTon: number; soldTon: number;
  pendingReservations: number; completedDeals: number; completedRevenueTry: number; paidCommissionTry: number;
  recentDeals: DealRow[];
}

export interface BuyerDashboard {
  activeReservations: number; ongoingDeals: number;
  completedPurchases: number; completedTon: number; completedSpendTry: number;
  savedSearches: number; unreadNotifications: number;
  recentDeals: DealRow[];
}

export interface AdminDashboard {
  userCount: number; companyCount: number;
  listingsByStatus: Record<string, number>;
  gmvTry: number; commissionFinalTry: number; commissionEstimatedTry: number;
  avgHoursToFirstReservation: number | null;
  monthly: { month: string; dealCount: number; volumeTry: number; commissionTry: number }[];
  cityDistribution: { city: string; listingCount: number; totalTon: number }[];
  diameterDemand: { diameterMm: number; reservationCount: number; reservedTon: number }[];
}
