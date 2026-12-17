import type { ListingDisplayStatus } from '../../shared/contracts';

export interface OptionItem {
  value: string;
  label: string;
}

export interface ListingMeta {
  diametersMm: number[];
  steelGrades: OptionItem[];
  lengthTypes: OptionItem[];
  materialConditions: OptionItem[];
  docTypes: OptionItem[];
}

export interface ListingFormValues {
  title: string;
  description: string;
  diameterMm: number;
  steelGrade: string;
  lengthType: string;
  avgLengthM: number | null;
  materialCondition: string;
  hasMillCertificate: boolean;
  totalQuantityTon: number;
  minOrderTon: number;
  unitPriceTry: number;
  city: string;
  district: string;
  addressLine: string;
  ownershipDeclared: boolean;
}

export const DISPLAY_STATUS_LABEL: Record<ListingDisplayStatus, string> = {
  DRAFT: 'Taslak',
  AVAILABLE: 'Müsait',
  RESERVED: 'Rezerve',
  SOLD: 'Satıldı',
  WITHDRAWN: 'Yayından Kalktı',
};

export const CONDITION_LABEL: Record<string, string> = {
  NEW_UNUSED: 'Yeni, kullanılmamış',
  SURPLUS_CLEAN: 'Temiz şantiye/depo fazlası',
  LIGHT_SURFACE_RUST: 'Hafif yüzey pası',
  BENT_OR_CUT: 'Bükülmüş / kesilmiş',
};

export const LENGTH_TYPE_LABEL: Record<string, string> = {
  STANDARD_12M: 'Standart 12 m',
  CUT_PIECES: 'Kesilmiş parça',
};
