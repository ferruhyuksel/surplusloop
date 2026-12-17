// features/reservation/types.ts — sahibi Emircan
// Sadece bu modüle özel tipler. Ortak tipler: src/shared/contracts.ts (Ek E.1).

export type ReservationStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'CANCELLED'
  | 'EXPIRED'
  | 'CONVERTED';

export type ReservationAction = 'ACCEPT' | 'REJECT' | 'CANCEL' | 'CREATE_AGREEMENT';

export interface ReservationResponse {
  id: number;
  listingId: number;
  listingTitle: string;
  diameterMm: number;
  steelGrade: string;
  city: string;
  district: string;
  buyerId: number;
  buyerName: string;
  buyerCompanyName: string | null;
  sellerId: number;
  sellerName: string;
  sellerCompanyName: string | null;
  quantityTon: number;
  unitPriceSnapshot: number;
  totalAmountTry: number;
  buyerNote: string | null;
  status: ReservationStatus;
  expiresAt: string | null;
  decidedAt: string | null;
  decisionReason: string | null;
  createdAt: string;
  updatedAt: string;
  allowedActions: ReservationAction[];
}

export interface CreateReservationPayload {
  quantityTon: number;
  buyerNote?: string;
}

export interface DecisionReasonPayload {
  reason: string;
}
