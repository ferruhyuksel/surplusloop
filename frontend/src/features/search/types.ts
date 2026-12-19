// features/search/types.ts — sahibi Polat
// Sadece bu modüle özel tipler. Ortak tipler: src/shared/contracts.ts (Ek E.1).

export interface SearchFilters {
  q: string;
  diameterMm: number[];
  steelGrade: string;
  condition: string[];
  lengthType: string;
  city: string;
  minAvailableTon: string;
  maxUnitPrice: string;
  hasMillCertificate: boolean;
  sort: SortKey;
  page: number;
}

export type SortKey = 'newest' | 'price_asc' | 'price_desc' | 'quantity_desc';

export interface SavedSearch {
  id: number;
  name: string;
  diameterMm: number | null;
  steelGrade: string | null;
  materialCondition: string | null;
  lengthType: string | null;
  city: string | null;
  minQuantityTon: number | null;
  maxUnitPriceTry: number | null;
  hasMillCertificate: boolean | null;
  active: boolean;
  createdAt: string;
}

export interface SavedSearchPayload {
  name: string;
  diameterMm?: number;
  steelGrade?: string;
  materialCondition?: string;
  lengthType?: string;
  city?: string;
  minQuantityTon?: number;
  maxUnitPriceTry?: number;
  hasMillCertificate?: boolean;
}

export const DIAMETERS = [8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32];

export const STEEL_GRADES = ['B420C', 'B500C'];

export const CONDITION_OPTIONS: { value: string; label: string }[] = [
  { value: 'NEW_UNUSED', label: 'Yeni, kullanılmamış' },
  { value: 'SURPLUS_CLEAN', label: 'Temiz şantiye/depo fazlası' },
  { value: 'LIGHT_SURFACE_RUST', label: 'Hafif yüzey pası' },
  { value: 'BENT_OR_CUT', label: 'Bükülmüş / kesilmiş' },
];

export const LENGTH_OPTIONS: { value: string; label: string }[] = [
  { value: 'STANDARD_12M', label: 'Standart 12 m' },
  { value: 'CUT_PIECES', label: 'Kesilmiş parçalar' },
];

export const SORT_OPTIONS: { value: SortKey; label: string }[] = [
  { value: 'newest', label: 'En yeni' },
  { value: 'price_asc', label: 'Fiyat (artan)' },
  { value: 'price_desc', label: 'Fiyat (azalan)' },
  { value: 'quantity_desc', label: 'Miktar (çoktan aza)' },
];

export const labelOf = (options: { value: string; label: string }[], value: string | null): string =>
  options.find((o) => o.value === value)?.label ?? value ?? '—';
