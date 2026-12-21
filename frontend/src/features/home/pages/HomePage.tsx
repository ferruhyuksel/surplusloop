import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import FactCheckIcon from '@mui/icons-material/FactCheck';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import LockClockIcon from '@mui/icons-material/LockClock';
import PaidIcon from '@mui/icons-material/Paid';
import SearchIcon from '@mui/icons-material/Search';
import VerifiedIcon from '@mui/icons-material/Verified';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import { Accordion, AccordionDetails, AccordionSummary, Alert, Box, Button, Chip, InputAdornment, LinearProgress, Paper, Stack, TextField, Typography } from '@mui/material';
import Grid from '@mui/material/Grid';
import { useQuery } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { ListingCard } from '../../listing/components/ListingCard';
import { getLatestListings } from '../api';

const DIAMETERS = [8, 10, 12, 14, 16, 20, 25, 32];

const STEPS = [
  { icon: <FactCheckIcon />, title: 'İlan ver', text: 'Fazla demiri çap, sınıf, miktar ve fiyatla yapılandırılmış ilan olarak yayınla.' },
  { icon: <LockClockIcon />, title: 'Rezerve et', text: 'İhtiyacın kadar tonu ayır. Aynı demir iki kişiye satılmaz.' },
  { icon: <PaidIcon />, title: 'Anlaş', text: 'Satıcı teklif verir, alıcı onaylar; komisyon baştan şeffaf.' },
  { icon: <LocalShippingIcon />, title: 'Teslim al', text: 'Teslimat kanıtla kaydedilir, onayla işlem kapanır.' },
];

const FAQ = [
  { q: 'Aynı demir iki kişiye satılabilir mi?', a: 'Hayır. Rezervasyon sırasında miktar kilitlenir; iki alıcı aynı tonajı aynı anda alamaz.' },
  { q: 'Rezervasyon süresi dolarsa ne olur?', a: 'Rezerve edilen miktar otomatik olarak tekrar müsait hale gelir.' },
  { q: 'Komisyon ne zaman belli olur?', a: 'Anlaşma önerisinde komisyon önizlemesi gösterilir; işlem onaylandığında o oran sabitlenir.' },
  { q: 'Fiyatlar nasıl belirleniyor?', a: 'Fiyatı satıcı ton başına belirler; alıcı çap, sınıf, durum ve konuma göre ilanları karşılaştırabilir.' },
];

const SERVICES = [
  { icon: <FactCheckIcon />, title: 'Yapılandırılmış ilan', text: 'Çap, sınıf, boy, durum, sertifika ve konum alanlarıyla eksiksiz ilan.' },
  { icon: <LockClockIcon />, title: 'Güvenli rezervasyon', text: 'Eşzamanlı taleplerde bile tonaj doğru kalır; süre dolunca otomatik serbest.' },
  { icon: <SearchIcon />, title: 'Kayıtlı arama', text: 'Aradığın demir yayınlandığında bildirim al, ilanı ilk sen gör.' },
  { icon: <LocalShippingIcon />, title: 'Teslimat kanıtı', text: 'İrsaliye fotoğrafıyla teslim kaydı, zaman çizelgesinde tüm adımlar.' },
];

const TRUST = [
  { icon: <LockClockIcon />, title: 'Çifte satış yok', text: 'Rezervasyonlar eşzamanlılık güvenli: iki alıcı aynı tonajı alamaz.' },
  { icon: <VerifiedIcon />, title: 'Sertifikalı malzeme', text: 'Fabrika test sertifikası olan ilanlar açıkça işaretlenir.' },
  { icon: <FactCheckIcon />, title: 'Kayıt altında', text: 'Her adım zaman çizelgesinde; anlaşma ve teslimat belgelenir.' },
];

function HeroPreview() {
  return (
    <Paper
      elevation={0}
      aria-label="Örnek ilan önizlemesi"
      sx={{ p: 2.5, borderRadius: 4, bgcolor: 'rgba(255,255,255,.96)', boxShadow: '0 30px 60px rgba(0,0,0,.35)', maxWidth: 340, ml: { md: 'auto' } }}
    >
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1.5}>
        <Chip size="small" color="success" label="Müsait" />
        <Chip size="small" variant="outlined" color="success" icon={<VerifiedIcon />} label="Sertifikalı" />
      </Stack>
      <Typography fontFamily='"Plus Jakarta Sans", sans-serif' fontWeight={800} fontSize={22}>Ø16 B500C</Typography>
      <Typography variant="body2" color="text.secondary" mb={2}>İzmir / Bornova · örnek ilan</Typography>
      <Stack direction="row" justifyContent="space-between" mb={0.5}>
        <Typography variant="caption" color="text.secondary">6 t rezerve</Typography>
        <Typography variant="caption" fontWeight={700}>4 t müsait</Typography>
      </Stack>
      <LinearProgress variant="determinate" value={60} sx={{ height: 8, borderRadius: 4, mb: 2 }} />
      <Stack direction="row" justifyContent="space-between" alignItems="baseline">
        <Typography variant="h6" color="primary.main" fontWeight={800}>21.500 ₺<Typography component="span" variant="caption" color="text.secondary"> / ton</Typography></Typography>
      </Stack>
    </Paper>
  );
}

export function HomePage() {
  const navigate = useNavigate();
  const [q, setQ] = useState('');
  const { data, isLoading, error } = useQuery({ queryKey: ['home', 'latest'], queryFn: () => getLatestListings(16) });

  const cities = new Set((data ?? []).map((l) => l.city)).size;
  const tons = Math.round((data ?? []).reduce((a, l) => a + l.availableTon, 0));
  const marquee = data ? [...data, ...data] : [];

  const goSearch = (text: string) => navigate(`/search${text.trim() ? `?q=${encodeURIComponent(text.trim())}` : ''}`);
  const onSearch = (e: FormEvent) => { e.preventDefault(); goSearch(q); };

  return (
    <Stack spacing={8} sx={{ mt: -4 }}>
      {/* HERO */}
      <Box
        sx={{
          mx: { xs: -2, sm: -3 }, px: { xs: 2, sm: 3 }, py: { xs: 6, md: 9 }, color: '#fff',
          background:
            'radial-gradient(900px 400px at 85% 0%, rgba(194,65,12,.45), transparent 60%), repeating-linear-gradient(90deg, rgba(255,255,255,.035) 0 2px, transparent 2px 28px), #0F172A',
        }}
      >
        <Grid container spacing={6} alignItems="center">
          <Grid item xs={12} md={7}>
            <Chip label="Şantiye fazlası demir için pazaryeri" size="small" sx={{ bgcolor: 'rgba(255,255,255,.12)', color: '#fff', mb: 2.5 }} />
            <Typography variant="h2" component="h1" sx={{ fontSize: { xs: 36, md: 56 }, lineHeight: 1.05, mb: 2 }}>
              Artan demiri <Box component="span" sx={{ color: '#FB923C' }}>güvenle</Box> sat, doğru fiyatla bul.
            </Typography>
            <Typography sx={{ color: '#CBD5E1', fontSize: 18, maxWidth: 560, mb: 4 }}>
              Fotoğraf ve telefon trafiği yerine net miktar, durum, konum ve fiyat. Rezervasyondan teslimata her adım kayıtlı.
            </Typography>
            <Box component="form" onSubmit={onSearch} sx={{ display: 'flex', gap: 1, maxWidth: 560 }}>
              <TextField
                fullWidth placeholder="Örn. Ø16 B500C İzmir" value={q} onChange={(e) => setQ(e.target.value)}
                InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon /></InputAdornment> }}
                inputProps={{ 'aria-label': 'İlan ara' }}
              />
              <Button type="submit" variant="contained" size="large" sx={{ px: 3 }}>Ara</Button>
            </Box>
            <Stack direction="row" spacing={1} useFlexGap flexWrap="wrap" sx={{ mt: 2.5 }}>
              <Typography variant="body2" sx={{ color: '#94A3B8', alignSelf: 'center' }}>Popüler:</Typography>
              {['Ø16 B500C', 'Ø12', 'Sertifikalı', 'İstanbul'].map((t) => (
                <Chip key={t} label={t} onClick={() => goSearch(t)} sx={{ bgcolor: 'rgba(255,255,255,.1)', color: '#fff', '&:hover': { bgcolor: 'rgba(255,255,255,.2)' } }} />
              ))}
            </Stack>
          </Grid>
          <Grid item xs={12} md={5} sx={{ display: { xs: 'none', md: 'block' } }}>
            <HeroPreview />
          </Grid>
        </Grid>
      </Box>

      {import.meta.env.DEV && (
        <Alert severity="info" sx={{ mt: '-32px !important' }}>
          Geliştirme modu: sağ üstteki <strong>Dev kullanıcı</strong> menüsünden demo kullanıcılarına geçebilirsiniz.
        </Alert>
      )}

      {/* VİTRİN ŞERİDİ + İSTATİSTİK */}
      {data && data.length > 0 && (
        <Box>
          <Box
            aria-label="Öne çıkan ilanlar"
            sx={{ overflow: 'hidden', mx: { xs: -2, sm: -3 }, py: 1,
              maskImage: 'linear-gradient(90deg, transparent, #000 8%, #000 92%, transparent)',
              '&:hover > div': { animationPlayState: 'paused' } }}
          >
            <Box sx={{ display: 'flex', gap: 2, width: 'max-content', animation: 'slideLeft 60s linear infinite',
              '@keyframes slideLeft': { to: { transform: 'translateX(-50%)' } },
              '@media (prefers-reduced-motion: reduce)': { animation: 'none' } }}>
              {marquee.map((l, i) => (
                <Paper key={`${l.id}-${i}`} variant="outlined" component={RouterLink} to={`/listings/${l.id}`}
                  aria-hidden={i >= data.length} tabIndex={i >= data.length ? -1 : 0}
                  sx={{ width: 210, p: 2, textDecoration: 'none', color: 'text.primary', flexShrink: 0, '&:hover': { borderColor: 'primary.main' } }}>
                  <Typography fontFamily='"Plus Jakarta Sans", sans-serif' fontWeight={800} fontSize={26}>Ø{l.diameterMm}</Typography>
                  <Typography variant="body2" color="text.secondary">{l.steelGrade} · {l.city}</Typography>
                  <Typography fontWeight={700} color="primary.main" mt={1}>{new Intl.NumberFormat('tr-TR').format(l.unitPriceTry)} ₺/t</Typography>
                </Paper>
              ))}
            </Box>
          </Box>
          <Grid container spacing={2} sx={{ mt: 2 }}>
            {[[String(data.length) + '+', 'aktif ilan'], [`${tons.toLocaleString('tr-TR')} t`, 'müsait demir'], [String(cities), 'şehirde'], ['Ø8–Ø32', 'çap aralığı']].map(([n, l]) => (
              <Grid item xs={6} md={3} key={l}>
                <Typography fontFamily='"Plus Jakarta Sans", sans-serif' fontWeight={800} fontSize={{ xs: 32, md: 44 }} lineHeight={1.1}>{n}</Typography>
                <Typography color="text.secondary">{l}</Typography>
              </Grid>
            ))}
          </Grid>
        </Box>
      )}

      {/* ÇAPA GÖRE GÖZAT */}
      <Box>
        <Typography variant="h4" component="h2" sx={{ mb: 0.5 }}>Çapa göre gözat</Typography>
        <Typography color="text.secondary" sx={{ mb: 3 }}>İhtiyacın olan çapı seç, uygun ilanları gör.</Typography>
        <Grid container spacing={1.5}>
          {DIAMETERS.map((d) => (
            <Grid item xs={6} sm={3} md={1.5} key={d}>
              <Paper
                variant="outlined" component={RouterLink} to={`/search?q=${encodeURIComponent(`Ø${d}`)}`}
                sx={{ display: 'block', p: 2, textAlign: 'center', textDecoration: 'none', color: 'text.primary', transition: 'all .15s',
                  '&:hover': { borderColor: 'primary.main', bgcolor: '#FFF7ED' }, '&:focus-visible': { outline: '2px solid', outlineColor: 'primary.main' } }}
              >
                <Typography fontFamily='"Plus Jakarta Sans", sans-serif' fontWeight={800} fontSize={24}>Ø{d}</Typography>
                <Typography variant="caption" color="text.secondary">mm</Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* ÜRÜNLER */}
      <Box>
        <Stack direction="row" justifyContent="space-between" alignItems="flex-end" sx={{ mb: 3 }}>
          <Box>
            <Typography variant="h4" component="h2">Güncel ilanlar</Typography>
            <Typography color="text.secondary">Yeni yayınlanan fazla demir stokları.</Typography>
          </Box>
          <Button component={RouterLink} to="/search" endIcon={<ArrowForwardIcon />}>Tümünü gör</Button>
        </Stack>
        {isLoading && <LoadingSpinner />}
        {error && <Alert severity="warning">İlanlar şu an yüklenemedi.</Alert>}
        {data && data.length === 0 && <Typography color="text.secondary">Henüz yayınlanmış ilan yok.</Typography>}
        <Grid container spacing={2.5}>
          {data?.slice(0, 8).map((l) => (
            <Grid item xs={12} sm={6} md={3} key={l.id}><ListingCard listing={l} /></Grid>
          ))}
        </Grid>
      </Box>

      {/* HİZMETLER */}
      <Box>
        <Typography variant="h4" component="h2" sx={{ mb: 0.5 }}>Sürecin her adımında yanındayız</Typography>
        <Typography color="text.secondary" sx={{ mb: 3 }}>İlandan teslimata kadar her şey tek platformda.</Typography>
        <Grid container spacing={2.5}>
          {SERVICES.map((s) => (
            <Grid item xs={12} sm={6} md={3} key={s.title}>
              <Paper variant="outlined" sx={{ p: 3, height: '100%', bgcolor: 'secondary.main', color: '#fff', borderColor: 'secondary.main' }}>
                <Box sx={{ color: '#FB923C', mb: 2 }}>{s.icon}</Box>
                <Typography fontWeight={800} fontSize={18} gutterBottom>{s.title}</Typography>
                <Typography variant="body2" sx={{ color: '#CBD5E1' }}>{s.text}</Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* NASIL ÇALIŞIR */}
      <Box>
        <Typography variant="h4" component="h2" sx={{ mb: 3 }}>Nasıl çalışır?</Typography>
        <Grid container spacing={2.5}>
          {STEPS.map((s, i) => (
            <Grid item xs={12} sm={6} md={3} key={s.title}>
              <Paper variant="outlined" sx={{ p: 3, height: '100%' }}>
                <Box sx={{ width: 44, height: 44, borderRadius: 2.5, bgcolor: '#FFF1E6', color: 'primary.main', display: 'grid', placeItems: 'center', mb: 2 }}>{s.icon}</Box>
                <Typography fontWeight={800} fontSize={18} gutterBottom>{i + 1}. {s.title}</Typography>
                <Typography variant="body2" color="text.secondary">{s.text}</Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* GÜVEN */}
      <Paper variant="outlined" sx={{ p: { xs: 3, md: 5 }, bgcolor: '#F1F5F9', borderColor: '#E2E8F0' }}>
        <Typography variant="h4" component="h2" sx={{ mb: 3 }}>Neden SurplusLoop?</Typography>
        <Grid container spacing={4}>
          {TRUST.map((t) => (
            <Grid item xs={12} md={4} key={t.title}>
              <Stack direction="row" spacing={2}>
                <Box sx={{ color: 'primary.main', pt: 0.3 }}>{t.icon}</Box>
                <Box>
                  <Typography fontWeight={800} gutterBottom>{t.title}</Typography>
                  <Typography variant="body2" color="text.secondary">{t.text}</Typography>
                </Box>
              </Stack>
            </Grid>
          ))}
        </Grid>
      </Paper>

      {/* KOMİSYON + SSS */}
      <Box><Grid container spacing={4}>
        <Grid item xs={12} md={5}>
          <Typography variant="h4" component="h2" sx={{ mb: 1 }}>Şeffaf komisyon</Typography>
          <Typography color="text.secondary" sx={{ mb: 2 }}>
            Üyelik ücreti yok. Komisyon yalnızca tamamlanan işlemde alınır ve anlaşma önerisinde önceden gösterilir. Oranlar yönetici tarafından yapılandırılır; onaylanan işlemin oranı sonradan değişmez.
          </Typography>
          <Button component={RouterLink} to="/register" variant="contained">Hemen başla</Button>
        </Grid>
        <Grid item xs={12} md={7}>
          <Typography variant="h4" component="h2" sx={{ mb: 2 }}>Sık sorulanlar</Typography>
          {FAQ.map((f) => (
            <Accordion key={f.q} variant="outlined" disableGutters sx={{ '&:before': { display: 'none' }, mb: 1, borderRadius: 2 }}>
              <AccordionSummary expandIcon={<ExpandMoreIcon />}><Typography fontWeight={700}>{f.q}</Typography></AccordionSummary>
              <AccordionDetails><Typography color="text.secondary">{f.a}</Typography></AccordionDetails>
            </Accordion>
          ))}
        </Grid>
      </Grid></Box>

      {/* CTA */}
      <Box sx={{ borderRadius: 4, p: { xs: 4, md: 6 }, textAlign: 'center', color: '#fff', bgcolor: 'secondary.main' }}>
        <Typography variant="h4" component="h2" sx={{ mb: 1 }}>Fazla demirin mi var?</Typography>
        <Typography sx={{ color: '#CBD5E1', mb: 3 }}>Dakikalar içinde ilan ver, ihtiyacı olan alıcıyla buluş.</Typography>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="center">
          <Button component={RouterLink} to="/register" variant="contained" size="large">Ücretsiz kayıt ol</Button>
          <Button component={RouterLink} to="/search" size="large" sx={{ color: '#fff', border: '1px solid rgba(255,255,255,.35)' }}>İlanlara göz at</Button>
        </Stack>
      </Box>
    </Stack>
  );
}
