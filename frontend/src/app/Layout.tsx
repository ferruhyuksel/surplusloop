import { Box, Container, Link, Stack, Typography } from '@mui/material';
import { Link as RouterLink, Outlet } from 'react-router-dom';
import { Navbar } from './Navbar';

export function Layout() {
  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      <Navbar />
      <Container component="main" maxWidth="lg" sx={{ py: 4, flexGrow: 1 }}>
        <Outlet />
      </Container>
      <Box component="footer" sx={{ bgcolor: 'secondary.main', color: '#CBD5E1', py: 4, mt: 4 }}>
        <Container maxWidth="lg">
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2}>
            <Box>
              <Typography fontFamily='"Plus Jakarta Sans", sans-serif' fontWeight={800} color="#fff">SurplusLoop</Typography>
              <Typography variant="body2" sx={{ maxWidth: 360, mt: 0.5 }}>
                Şantiyelerde artan inşaat demirini güvenle buluşturan pazaryeri.
              </Typography>
            </Box>
            <Stack direction="row" spacing={3} alignItems="flex-start">
              <Link component={RouterLink} to="/search" color="inherit" underline="hover">İlanlar</Link>
              <Link component={RouterLink} to="/register" color="inherit" underline="hover">Kayıt ol</Link>
              <Link component={RouterLink} to="/login" color="inherit" underline="hover">Giriş</Link>
            </Stack>
          </Stack>
          <Typography variant="caption" sx={{ display: 'block', mt: 3, color: '#94A3B8' }}>
            © 2026 SurplusLoop · Üniversite dönem projesi
          </Typography>
        </Container>
      </Box>
    </Box>
  );
}
