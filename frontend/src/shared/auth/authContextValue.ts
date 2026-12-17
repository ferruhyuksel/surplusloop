import { createContext, useContext } from 'react';
import type { CurrentUser, Role } from '../contracts';

export interface AuthContextValue {
  user: CurrentUser | null;
  isAuthenticated: boolean;
  hasRole: (role: Role) => boolean;
  hasAnyRole: (roles: Role[]) => boolean;
  /** Gerçek login (Sprint 1 — Ferruh) bu metodu çağırır. */
  loginWithToken: (token: string, user: CurrentUser) => void;
  /** Profil güncellenince navbar'daki bilgileri tazelemek için. */
  updateCurrentUser: (user: CurrentUser) => void;
  /** Sadece dev modu: DevUserSwitcher kullanır. */
  switchDevUser: (user: CurrentUser | null) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>');
  return ctx;
}
