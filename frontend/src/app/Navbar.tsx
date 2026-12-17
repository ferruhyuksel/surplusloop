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
    <AppBar position="sticky" elevation={1}>
      <Toolbar sx={{ gap: 2, flexWrap: 'wrap', py: 1 }}>
        <Typography variant="h6" component={RouterLink} to="/" sx={{ color: 'inherit', textDecoration: 'none', fontWeight: 700 }}>
          SurplusLoop
        </Typography>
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
            <Button color="inherit" component={RouterLink} to="/register" size="small" variant="outlined">Kayıt ol</Button>
          </>
        )}
      </Toolbar>
    </AppBar>
  );
}
