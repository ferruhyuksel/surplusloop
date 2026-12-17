// Ek E.1 — ortak frontend sözleşmesi (sahibi Ferruh). Değişiklik: Bölüm 1.4 (sadece ekleme).
export type Role = 'BUYER' | 'SELLER' | 'ADMIN';
export type ListingDisplayStatus = 'DRAFT' | 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'WITHDRAWN';

export interface ApiError {
  timestamp: string; status: number; code: string; message: string; path: string;
  fieldErrors: { field: string; message: string }[];
}
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }

export interface StockSnapshot { listingId: number; totalTon: number; reservedTon: number; soldTon: number; availableTon: number; }

export interface ListingSummary {
  id: number; sellerId: number; sellerCompanyName: string; title: string;
  diameterMm: number; steelGrade: string; lengthType: string; materialCondition: string;
  hasMillCertificate: boolean; city: string; district: string;
  unitPriceTry: number; minOrderTon: number; availableTon: number;
  displayStatus: ListingDisplayStatus; coverPhotoUrl: string | null; publishedAt: string | null;
}

export interface ListingDetail extends ListingSummary {
  description: string; avgLengthM: number | null; addressLine: string | null;
  stock: StockSnapshot;
  photos: { id: number; url: string }[];
  documents: { id: number; url: string; docType: string; name: string }[];
  allowedActions: string[];   // 'EDIT' | 'PUBLISH' | 'WITHDRAW' | 'REPUBLISH' | 'DELETE'
}

export interface CurrentUser { id: number; fullName: string; email: string; companyName: string | null; roles: Role[]; }
