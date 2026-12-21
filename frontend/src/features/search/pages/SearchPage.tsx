import CompareArrowsIcon from '@mui/icons-material/CompareArrows';
import SaveOutlinedIcon from '@mui/icons-material/SaveOutlined';
import {
  Alert,
  Box,
  Button,
  Checkbox,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControlLabel,
  MenuItem,
  Pagination,
  Paper,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import type { ListingSummary } from '../../../shared/contracts';
import { ListingCard } from '../../listing/components/ListingCard';
import { createSavedSearch, searchListings } from '../api';
import { CompareDrawer } from '../components/CompareDrawer';
import {
  CONDITION_OPTIONS,
  DIAMETERS,
  LENGTH_OPTIONS,
  SORT_OPTIONS,
  STEEL_GRADES,
  type SavedSearchPayload,
  type SearchFilters,
  type SortKey,
} from '../types';

const MAX_COMPARE = 3;

/** URL sorgu parametrelerinden filtreleri okur — filtreler URL'de saklanır (paylaşılabilir arama). */
function readFilters(params: URLSearchParams): SearchFilters {
  const sort = params.get('sort') as SortKey | null;
  return {
    q: params.get('q') ?? '',
    diameterMm: params.getAll('diameterMm').map(Number).filter((n) => Number.isFinite(n)),
    steelGrade: params.get('steelGrade') ?? '',
    condition: params.getAll('condition'),
    lengthType: params.get('lengthType') ?? '',
    city: params.get('city') ?? '',
    minAvailableTon: params.get('minAvailableTon') ?? '',
    maxUnitPrice: params.get('maxUnitPrice') ?? '',
    hasMillCertificate: params.get('hasMillCertificate') === 'true',
    sort: SORT_OPTIONS.some((o) => o.value === sort) ? (sort as SortKey) : 'newest',
    page: Math.max(0, Number(params.get('page') ?? 0) || 0),
  };
}

function writeFilters(f: SearchFilters): URLSearchParams {
  const p = new URLSearchParams();
  if (f.q) p.set('q', f.q);
  f.diameterMm.forEach((d) => p.append('diameterMm', String(d)));
  if (f.steelGrade) p.set('steelGrade', f.steelGrade);
  f.condition.forEach((c) => p.append('condition', c));
  if (f.lengthType) p.set('lengthType', f.lengthType);
  if (f.city) p.set('city', f.city);
  if (f.minAvailableTon) p.set('minAvailableTon', f.minAvailableTon);
  if (f.maxUnitPrice) p.set('maxUnitPrice', f.maxUnitPrice);
  if (f.hasMillCertificate) p.set('hasMillCertificate', 'true');
  if (f.sort !== 'newest') p.set('sort', f.sort);
  if (f.page > 0) p.set('page', String(f.page));
  return p;
}

/** Arama sayfası: filtre paneli, sıralama, ilan kartları, sayfalama, karşılaştırma ve "aramayı kaydet". */
export function SearchPage(): JSX.Element {
  const [params, setParams] = useSearchParams();
  const filters = useMemo(() => readFilters(params), [params]);
  const { hasRole } = useAuth();
  const isBuyer = hasRole('BUYER');

  const [compare, setCompare] = useState<ListingSummary[]>([]);
  const [compareOpen, setCompareOpen] = useState(false);
  const [saveOpen, setSaveOpen] = useState(false);
  const [saveName, setSaveName] = useState('');
  const [saveFeedback, setSaveFeedback] = useState<{ severity: 'success' | 'error'; message: string } | null>(null);

  const query = useQuery({
    queryKey: ['search', params.toString()],
    queryFn: () => searchListings(filters),
  });

  const update = (patch: Partial<SearchFilters>) =>
    setParams(writeFilters({ ...filters, page: 0, ...patch }), { replace: true });

  const toggleDiameter = (d: number) =>
    update({
      diameterMm: filters.diameterMm.includes(d) ? filters.diameterMm.filter((x) => x !== d) : [...filters.diameterMm, d],
    });

  const toggleCompare = (listing: ListingSummary) =>
    setCompare((prev) => {
      if (prev.some((l) => l.id === listing.id)) return prev.filter((l) => l.id !== listing.id);
      return prev.length >= MAX_COMPARE ? prev : [...prev, listing];
    });

  const hasAnyFilter =
    filters.diameterMm.length > 0 || !!filters.steelGrade || filters.condition.length > 0 || !!filters.lengthType ||
    !!filters.city || !!filters.minAvailableTon || !!filters.maxUnitPrice || filters.hasMillCertificate;
  const tooManyForSave = filters.diameterMm.length > 1 || filters.condition.length > 1;

  const saveMut = useMutation({
    mutationFn: (payload: SavedSearchPayload) => createSavedSearch(payload),
    onSuccess: () => {
      setSaveOpen(false);
      setSaveName('');
      setSaveFeedback({ severity: 'success', message: 'Arama kaydedildi. Uyan yeni ilan yayınlanınca bildirim alacaksınız.' });
    },
    onError: (e) => setSaveFeedback({ severity: 'error', message: errorMessage(e) }),
  });

  const submitSave = () => {
    saveMut.mutate({
      name: saveName.trim(),
      diameterMm: filters.diameterMm[0],
      steelGrade: filters.steelGrade || undefined,
      materialCondition: filters.condition[0],
      lengthType: filters.lengthType || undefined,
      city: filters.city || undefined,
      minQuantityTon: filters.minAvailableTon ? Number(filters.minAvailableTon) : undefined,
      maxUnitPriceTry: filters.maxUnitPrice ? Number(filters.maxUnitPrice) : undefined,
      hasMillCertificate: filters.hasMillCertificate || undefined,
    });
  };

  const data = query.data;

  return (
    <Box>
      <PageHeader
        title="İlan ara"
        subtitle="Çap, sınıf, durum ve şehre göre müsait demir ilanlarını bulun."
        actions={
          <>
            <Button startIcon={<CompareArrowsIcon />} disabled={compare.length === 0} onClick={() => setCompareOpen(true)}>
              Karşılaştır ({compare.length})
            </Button>
            {isBuyer && (
              <Button variant="outlined" startIcon={<SaveOutlinedIcon />} disabled={!hasAnyFilter} onClick={() => setSaveOpen(true)}>
                Bu aramayı kaydet
              </Button>
            )}
          </>
        }
      />

      {saveFeedback && (
        <Alert severity={saveFeedback.severity} sx={{ mb: 2 }} onClose={() => setSaveFeedback(null)}>
          {saveFeedback.message}
        </Alert>
      )}

      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '280px 1fr' } }}>
        <Paper variant="outlined" sx={{ p: 2, alignSelf: 'start' }}>
          <Stack spacing={2}>
            <TextField size="small" label="Ara" value={filters.q} onChange={(e) => update({ q: e.target.value })} />
            <Box>
              <Typography variant="subtitle2" mb={0.5}>Çap (mm)</Typography>
              <Stack direction="row" flexWrap="wrap" gap={0.5}>
                {DIAMETERS.map((d) => (
                  <Chip
                    key={d}
                    label={`Ø${d}`}
                    size="small"
                    color={filters.diameterMm.includes(d) ? 'primary' : 'default'}
                    variant={filters.diameterMm.includes(d) ? 'filled' : 'outlined'}
                    onClick={() => toggleDiameter(d)}
                  />
                ))}
              </Stack>
            </Box>
            <TextField select size="small" label="Çelik sınıfı" value={filters.steelGrade} onChange={(e) => update({ steelGrade: e.target.value })}>
              <MenuItem value="">Hepsi</MenuItem>
              {STEEL_GRADES.map((g) => <MenuItem key={g} value={g}>{g}</MenuItem>)}
            </TextField>
            <TextField
              select size="small" label="Malzeme durumu" SelectProps={{ multiple: true }}
              value={filters.condition} onChange={(e) => update({ condition: e.target.value as unknown as string[] })}
            >
              {CONDITION_OPTIONS.map((o) => <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>)}
            </TextField>
            <TextField select size="small" label="Boy tipi" value={filters.lengthType} onChange={(e) => update({ lengthType: e.target.value })}>
              <MenuItem value="">Hepsi</MenuItem>
              {LENGTH_OPTIONS.map((o) => <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>)}
            </TextField>
            <TextField size="small" label="Şehir" value={filters.city} onChange={(e) => update({ city: e.target.value })} />
            <TextField size="small" type="number" label="En az müsait ton" value={filters.minAvailableTon} inputProps={{ min: 0, step: 0.5 }}
              onChange={(e) => update({ minAvailableTon: e.target.value })} />
            <TextField size="small" type="number" label="En çok birim fiyat (TL)" value={filters.maxUnitPrice} inputProps={{ min: 1 }}
              onChange={(e) => update({ maxUnitPrice: e.target.value })} />
            <FormControlLabel
              control={<Checkbox checked={filters.hasMillCertificate} onChange={(e) => update({ hasMillCertificate: e.target.checked })} />}
              label="Sertifikalı"
            />
            {hasAnyFilter && <Button size="small" onClick={() => setParams(new URLSearchParams(), { replace: true })}>Filtreleri temizle</Button>}
          </Stack>
        </Paper>

        <Box>
          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
            <Typography color="text.secondary">{data ? `${data.totalElements} ilan bulundu` : ' '}</Typography>
            <TextField select size="small" label="Sırala" value={filters.sort} sx={{ minWidth: 200 }}
              onChange={(e) => update({ sort: e.target.value as SortKey })}>
              {SORT_OPTIONS.map((o) => <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>)}
            </TextField>
          </Stack>

          {query.isLoading && <LoadingSpinner />}
          {query.isError && <Alert severity="error">{errorMessage(query.error)}</Alert>}
          {data && data.content.length === 0 && (
            <EmptyState title="Sonuç bulunamadı" description="Filtreleri gevşetmeyi deneyin." />
          )}
          {data && data.content.length > 0 && (
            <>
              <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: 'repeat(2, 1fr)', lg: 'repeat(3, 1fr)' } }}>
                {data.content.map((l) => (
                  <ListingCard key={l.id} listing={l} selected={compare.some((c) => c.id === l.id)} onCompareToggle={() => toggleCompare(l)} />
                ))}
              </Box>
              {data.totalPages > 1 && (
                <Stack alignItems="center" mt={3}>
                  <Pagination count={data.totalPages} page={filters.page + 1} onChange={(_, p) => setParams(writeFilters({ ...filters, page: p - 1 }))} />
                </Stack>
              )}
            </>
          )}
          {compare.length >= MAX_COMPARE && (
            <Typography variant="caption" color="text.secondary">En fazla {MAX_COMPARE} ilan karşılaştırılabilir.</Typography>
          )}
        </Box>
      </Box>

      <CompareDrawer
        open={compareOpen}
        listings={compare}
        onClose={() => setCompareOpen(false)}
        onRemove={(id) => setCompare((prev) => prev.filter((l) => l.id !== id))}
      />

      <Dialog open={saveOpen} onClose={() => setSaveOpen(false)} fullWidth maxWidth="xs">
        <DialogTitle>Aramayı kaydet</DialogTitle>
        <DialogContent>
          {tooManyForSave && (
            <Alert severity="info" sx={{ mb: 2 }}>
              Kayıtlı arama tek çap ve tek malzeme durumu destekler; ilk seçiminiz kaydedilecek.
            </Alert>
          )}
          <TextField autoFocus fullWidth margin="dense" label="Arama adı" value={saveName} inputProps={{ maxLength: 80 }}
            onChange={(e) => setSaveName(e.target.value)} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSaveOpen(false)}>Vazgeç</Button>
          <Button variant="contained" disabled={!saveName.trim() || saveMut.isPending} onClick={submitSave}>Kaydet</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
