import type { Role } from '../shared/contracts';

/**
 * Navbar menüsü (Bölüm 5.3).
 * - roles verilmezse: herkes görür
 * - roles: [] → sadece giriş yapmış kullanıcılar
 * - roles: ['SELLER'] → o rollerden en az birine sahip olanlar
 */
export interface NavItem {
  label: string;
  path: string;
  roles?: Role[];
}

export const NAV_ITEMS: NavItem[] = [
  { label: 'Ara', path: '/search' },
  { label: 'Pano', path: '/dashboard', roles: [] },
  { label: 'İlanlarım', path: '/my/listings', roles: ['SELLER'] },
  { label: 'Yeni ilan', path: '/listings/new', roles: ['SELLER'] },
  { label: 'Gelen rezervasyonlar', path: '/my/incoming-reservations', roles: ['SELLER'] },
  { label: 'Rezervasyonlarım', path: '/my/reservations', roles: ['BUYER'] },
  { label: 'Kayıtlı aramalar', path: '/my/saved-searches', roles: ['BUYER'] },
  { label: 'İşlemlerim', path: '/my/transactions', roles: [] },
  { label: 'Kullanıcılar', path: '/admin/users', roles: ['ADMIN'] },
  { label: 'Komisyon', path: '/admin/commission', roles: ['ADMIN'] },
  { label: 'Platform panosu', path: '/admin/dashboard', roles: ['ADMIN'] },
];
