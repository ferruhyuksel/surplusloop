import { Navigate, useLocation } from 'react-router-dom';
import type { ReactNode } from 'react';
import type { Role } from '../shared/contracts';
import { useAuth } from '../shared/auth/authContextValue';
import { PlaceholderPage } from '../shared/components/PlaceholderPage';

/** Girişsiz → /login'e yönlendirir; rol yetmiyorsa 403 mesajı gösterir. */
export function ProtectedRoute({ roles, children }: { roles?: Role[]; children: ReactNode }) {
  const { isAuthenticated, hasAnyRole } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  if (roles && roles.length > 0 && !hasAnyRole(roles)) {
    return <PlaceholderPage title="Erişim yok" owner="—" description={`Bu sayfa için gereken rol: ${roles.join(' / ')}`} />;
  }
  return <>{children}</>;
}
