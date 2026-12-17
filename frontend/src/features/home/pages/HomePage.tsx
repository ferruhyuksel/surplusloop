import { Alert, Button, Paper, Typography } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';

// features/home/pages/HomePage.tsx — sahibi Yusuf. KİT PLACEHOLDER (Bölüm 12.2-C'de gerçek ana sayfa).
export function HomePage() {
  return (
    <Paper variant="outlined" sx={{ p: 4 }}>
      <Typography variant="h4" fontWeight={700} gutterBottom>SurplusLoop</Typography>
      <Typography sx={{ mb: 2 }}>
        İnşaat fazlası nervürlü demiri yapılandırılmış ilanlarla alın, satın, rezerve edin.
      </Typography>
      {import.meta.env.DEV && (
        <Alert severity="info" sx={{ mb: 2 }}>
          Geliştirme modu: sağ üstteki <strong>Dev kullanıcı</strong> menüsünden Ek D demo kullanıcılarına geçebilirsiniz.
        </Alert>
      )}
      <Button variant="contained" component={RouterLink} to="/search">İlanları ara</Button>
    </Paper>
  );
}
