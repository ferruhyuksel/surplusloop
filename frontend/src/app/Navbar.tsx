import { AppBar, Box, Button, Toolbar, Typography } from '@mui/material';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { NotificationBell } from '../features/notification/components/NotificationBell';
import { DevUserSwitcher } from '../shared/auth/DevUserSwitcher';
import { useAuth } from '../shared/auth/authContextValue';
import { NAV_ITEMS } from './navConfig';

export function Navbar() {
  const { user, isAuthenticated, hasAnyRole, logout } = useAuth();
  const navigate = useNavigate();

  const visibleItems = NAV_ITEMS.filter((item) => {
    if (item.roles === undefined) return true;
    if (!isAuthenticated) return false;
    return item.roles.length === 0 || hasAnyRole(item.roles);
  });

  return (
    <AppBar position="sticky" color="inherit" elevation={0} sx={{ bgcolor: 'rgba(255,255,255,.92)', backdropFilter: 'blur(8px)', borderBottom: 1, borderColor: 'divider', color: 'text.primary' }}>
      <Toolbar sx={{ gap: 2, flexWrap: 'wrap', py: 1 }}>
        <Box component={RouterLink} to="/" sx={{ display: 'flex', alignItems: 'center', gap: 1, textDecoration: 'none', color: 'inherit' }} aria-label="SurplusLoop ana sayfa">
          <Box aria-hidden sx={{ width: 32, height: 32, borderRadius: 2, bgcolor: 'primary.main', display: 'grid', placeItems: 'center' }}>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" strokeWidth="2.4" strokeLinecap="round"><path d="M5 8h14M5 12h14M5 16h14" /></svg>
          </Box>
          <Typography component="span" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 800, fontSize: 20, letterSpacing: '-0.02em' }}>
            SurplusLoop
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', gap: 0.5, flexWrap: 'wrap', flexGrow: 1 }}>
          {visibleItems.map((item) => (
            <Button key={item.path} color="inherit" component={RouterLink} to={item.path} size="small">
              {item.label}
            </Button>
          ))}
        </Box>
        {import.meta.env.DEV && <DevUserSwitcher />}
        {isAuthenticated ? (
          <>
            <NotificationBell />
            <Button color="inherit" component={RouterLink} to="/profile" size="small">
              {user?.fullName}
            </Button>
            <Button
              color="inherit"
              size="small"
              onClick={() => {
                logout();
                navigate('/');
              }}
            >
              Çıkış
            </Button>
          </>
        ) : (
          <>
            <Button color="inherit" component={RouterLink} to="/login" size="small">Giriş</Button>
            <Button component={RouterLink} to="/register" size="small" variant="contained">Kayıt ol</Button>
          </>
        )}
      </Toolbar>
    </AppBar>
  );
}
