// features/search/mocks.ts — sahibi Polat
// VITE_USE_MOCKS=true iken api.ts'in döndüreceği sahte veriler. Ek D ID'lerini kullan (Ek E.3).
import type { ListingSummary, PageResponse } from '../../shared/contracts';
import type { SavedSearch } from './types';

const base = {
  sellerId: 2, hasMillCertificate: true, minOrderTon: 1, displayStatus: 'AVAILABLE' as const,
  coverPhotoUrl: null, publishedAt: '2026-12-14T09:00:00Z', lengthType: 'STANDARD_12M',
};

export const MOCK_LISTINGS: ListingSummary[] = [
  { ...base, id: 1001, sellerCompanyName: 'Yıldız İnşaat', title: 'Ø16 B500C fazla demir — Bornova şantiyesi', diameterMm: 16, steelGrade: 'B500C', materialCondition: 'SURPLUS_CLEAN', city: 'İzmir', district: 'Bornova', unitPriceTry: 21500, availableTon: 10 },
  { ...base, id: 1002, sellerCompanyName: 'Yıldız İnşaat', title: 'Ø12 B420C sıfır demir', diameterMm: 12, steelGrade: 'B420C', materialCondition: 'NEW_UNUSED', city: 'İzmir', district: 'Karşıyaka', unitPriceTry: 20000, availableTon: 2.5 },
  { ...base, id: 1003, sellerId: 3, sellerCompanyName: 'Ege Demir Ticaret', title: 'Ø20 B500C hafif paslı', diameterMm: 20, steelGrade: 'B500C', materialCondition: 'LIGHT_SURFACE_RUST', hasMillCertificate: false, city: 'Manisa', district: 'Yunusemre', unitPriceTry: 18000, availableTon: 20 },
  { ...base, id: 1004, sellerId: 3, sellerCompanyName: 'Ege Demir Ticaret', title: 'Ø16 B420C kesik parça', diameterMm: 16, steelGrade: 'B420C', lengthType: 'CUT_PIECES', materialCondition: 'BENT_OR_CUT', hasMillCertificate: false, city: 'İstanbul', district: 'Kadıköy', unitPriceTry: 22500, availableTon: 2 },
];

export function mockSearch(filters: { diameterMm: number[]; city: string; q: string }): PageResponse<ListingSummary> {
  const content = MOCK_LISTINGS.filter(
    (l) =>
      (filters.diameterMm.length === 0 || filters.diameterMm.includes(l.diameterMm)) &&
      (!filters.city || l.city.toLowerCase() === filters.city.toLowerCase()) &&
      (!filters.q || l.title.toLowerCase().includes(filters.q.toLowerCase())),
  );
  return { content, page: 0, size: 12, totalElements: content.length, totalPages: 1 };
}

export const MOCK_SAVED_SEARCHES: SavedSearch[] = [
  { id: 4001, name: 'İzmir Ø16 B500C', diameterMm: 16, steelGrade: 'B500C', materialCondition: null, lengthType: null, city: 'İzmir', minQuantityTon: 5, maxUnitPriceTry: null, hasMillCertificate: null, active: true, createdAt: '2026-12-10T08:00:00Z' },
  { id: 4002, name: 'Ucuz Ø12', diameterMm: 12, steelGrade: null, materialCondition: null, lengthType: null, city: null, minQuantityTon: null, maxUnitPriceTry: 21000, hasMillCertificate: null, active: true, createdAt: '2026-12-11T08:00:00Z' },
];
