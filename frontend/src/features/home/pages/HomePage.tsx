import SearchIcon from '@mui/icons-material/Search';
import { Alert, Box, Button, InputAdornment, Paper, Stack, TextField, Typography } from '@mui/material';
import Grid from '@mui/material/Grid';
import { useQuery } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { ListingCard } from '../../listing/components/ListingCard';
import { getLatestListings } from '../api';

const STEPS = [
  { title: '1. İlan ver', text: 'Satıcı fazla demiri çap, sınıf, miktar ve fiyatla yapılandırılmış ilan olarak yayınlar.' },
  { title: '2. Ara ve rezerve et', text: 'Alıcı filtreleyip karşılaştırır, ihtiyacı kadar tonu rezerve eder; aynı demir iki kişiye satılmaz.' },
  { title: '3. Anlaşın', text: 'Satıcı anlaşma önerir, alıcı onaylar; komisyon şeffaf biçimde hesaplanır.' },
  { title: '4. Teslim ve tamamla', text: 'Teslimat kanıtla kaydedilir, alıcı onaylayınca işlem kapanır.' },
];

export function HomePage() {
  const navigate = useNavigate();
  const [q, setQ] = useState('');
  const { data, isLoading, error } = useQuery({ queryKey: ['home', 'latest'], queryFn: () => getLatestListings(6) });

  const onSearch = (e: FormEvent) => {
    e.preventDefault();
    navigate(`/search${q.trim() ? `?q=${encodeURIComponent(q.trim())}` : ''}`);
  };

  return (
    <Stack spacing={5}>
      <Paper variant="outlined" sx={{ p: { xs: 3, md: 6 } }}>
        <Typography variant="h3" component="h1" fontWeight={800} gutterBottom>SurplusLoop</Typography>
        <Typography variant="h6" color="text.secondary" sx={{ mb: 3, maxWidth: 720 }}>
          Şantiyelerde artan nervürlü inşaat demirini, ihtiyacı olan firmayla güvenle buluşturan pazaryeri.
          Belirsiz fotoğraf ve telefon trafiği yerine net miktar, durum, konum ve fiyat.
        </Typography>
        <Box component="form" onSubmit={onSearch} sx={{ display: 'flex', gap: 1, maxWidth: 560 }}>
          <TextField
            fullWidth size="small" placeholder="Örn. Ø16 B500C İzmir" value={q} onChange={(e) => setQ(e.target.value)}
            InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon /></InputAdornment> }}
            inputProps={{ 'aria-label': 'İlan ara' }}
          />
          <Button type="submit" variant="contained">Ara</Button>
        </Box>
        {import.meta.env.DEV && (
          <Alert severity="info" sx={{ mt: 3 }}>
            Geliştirme modu: sağ üstteki <strong>Dev kullanıcı</strong> menüsünden Ek D demo kullanıcılarına geçebilirsiniz.
          </Alert>
        )}
      </Paper>

      <Box>
        <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
          <Typography variant="h5" fontWeight={700}>Son ilanlar</Typography>
          <Button component={RouterLink} to="/search">Tümünü gör</Button>
        </Stack>
        {isLoading && <LoadingSpinner />}
        {error && <Alert severity="warning">İlanlar şu an yüklenemedi.</Alert>}
        {data && data.length === 0 && <Typography color="text.secondary">Henüz yayınlanmış ilan yok.</Typography>}
        <Grid container spacing={2}>
          {data?.map((l) => (
            <Grid item xs={12} sm={6} md={4} key={l.id}><ListingCard listing={l} /></Grid>
          ))}
        </Grid>
      </Box>

      <Box>
        <Typography variant="h5" fontWeight={700} sx={{ mb: 2 }}>Nasıl çalışır?</Typography>
        <Grid container spacing={2}>
          {STEPS.map((s) => (
            <Grid item xs={12} sm={6} md={3} key={s.title}>
              <Paper variant="outlined" sx={{ p: 2, height: '100%' }}>
                <Typography fontWeight={700} gutterBottom>{s.title}</Typography>
                <Typography variant="body2" color="text.secondary">{s.text}</Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>
    </Stack>
  );
}
