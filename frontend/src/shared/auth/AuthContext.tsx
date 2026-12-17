import { useCallback, useMemo, useState, type ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import type { CurrentUser, Role } from '../contracts';
import { AuthContext, type AuthContextValue } from './authContextValue';
import { clearSession, readStoredUser, saveDevUser, saveSession } from './authStorage';

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [user, setUser] = useState<CurrentUser | null>(() => readStoredUser());

  const loginWithToken = useCallback(
    (token: string, u: CurrentUser) => {
      saveSession(token, u);
      setUser(u);
      queryClient.clear();
    },
    [queryClient],
  );

  const switchDevUser = useCallback(
    (u: CurrentUser | null) => {
      if (u) saveDevUser(u);
      else clearSession();
      setUser(u);
      queryClient.clear();
    },
    [queryClient],
  );

  const logout = useCallback(() => {
    clearSession();
    setUser(null);
    queryClient.clear();
  }, [queryClient]);

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated: user !== null,
      hasRole: (role: Role) => user?.roles.includes(role) ?? false,
      hasAnyRole: (roles: Role[]) => roles.some((r) => user?.roles.includes(r) ?? false),
      loginWithToken,
      switchDevUser,
      logout,
    }),
    [user, loginWithToken, switchDevUser, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
