import type { CurrentUser } from '../contracts';

/** Ek D.1 demo kullanıcıları (şifre: Demo1234). DevUserSwitcher bunları listeler. */
export const DEV_USERS: CurrentUser[] = [
  { id: 1, fullName: 'Platform Admin', email: 'admin@surplusloop.test', companyName: null, roles: ['ADMIN'] },
  { id: 2, fullName: 'Ahmet Yıldız', email: 'satici1@surplusloop.test', companyName: 'Yıldız İnşaat', roles: ['SELLER'] },
  { id: 3, fullName: 'Mehmet Ege', email: 'satici2@surplusloop.test', companyName: 'Ege Demir Ticaret', roles: ['SELLER'] },
  { id: 4, fullName: 'Ayşe Kaya', email: 'alici1@surplusloop.test', companyName: 'Kaya Yapı', roles: ['BUYER'] },
  { id: 5, fullName: 'Zeynep Deniz', email: 'alici2@surplusloop.test', companyName: 'Deniz Konut', roles: ['BUYER'] },
  { id: 6, fullName: 'Can Atlas', email: 'karma@surplusloop.test', companyName: 'Atlas Yapı', roles: ['BUYER', 'SELLER'] },
];
