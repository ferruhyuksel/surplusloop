// features/home/mocks.ts — sahibi Yusuf
// VITE_USE_MOCKS=true iken api.ts'in döndüreceği sahte veriler. Ek D ID'lerini kullan (Ek E.3).
import type { ListingSummary } from '../../shared/contracts';
import { mockListings } from '../listing/mocks';

export const mockLatestListings: ListingSummary[] = mockListings.filter((l) => l.displayStatus === 'AVAILABLE');
