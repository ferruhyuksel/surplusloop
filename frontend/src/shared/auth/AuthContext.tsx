import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import type { CurrentUser, Role } from '../contracts';
import { AuthContext, type AuthContextValue } from './authContextValue';
import { AUTH_EXPIRED_EVENT } from '../api/client';
import { clearSession, readDevUser, readStoredUser, readToken, saveDevUser, saveSession, updateStoredUser } from './authStorage';

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [user, setUser] = useState<CurrentUser | null>(() => {
    // Dev kullanıcısı sadece dev modunda geçerli; prod build'de token yoksa oturum yok sayılır.
    if (!readToken() && !(import.meta.env.DEV && readDevUser())) return null;
    return readStoredUser();
  });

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

  const updateCurrentUser = useCallback((u: CurrentUser) => {
    updateStoredUser(u);
    setUser(u);
  }, []);

  // Token süresi doldu / kullanıcı askıya alındı → API 401 döner → oturumu kapat.
  useEffect(() => {
    const onExpired = () => logout();
    window.addEventListener(AUTH_EXPIRED_EVENT, onExpired);
    return () => window.removeEventListener(AUTH_EXPIRED_EVENT, onExpired);
  }, [logout]);

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated: user !== null,
      hasRole: (role: Role) => user?.roles.includes(role) ?? false,
      hasAnyRole: (roles: Role[]) => roles.some((r) => user?.roles.includes(r) ?? false),
      loginWithToken,
      updateCurrentUser,
      switchDevUser,
      logout,
    }),
    [user, loginWithToken, updateCurrentUser, switchDevUser, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
