import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import SearchIcon from '@mui/icons-material/Search';
import { Alert, Box, Button, Card, CardContent, Chip, IconButton, Stack, Switch, Tooltip, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { deleteSavedSearch, fetchSavedSearches, patchSavedSearch } from '../api';
import { CONDITION_OPTIONS, labelOf, type SavedSearch } from '../types';

/** Kayıtlı aramanın "Çalıştır" bağlantısı: aynı ölçütlerle /search sayfasını açar. */
function searchLink(s: SavedSearch): string {
  const p = new URLSearchParams();
  if (s.diameterMm) p.set('diameterMm', String(s.diameterMm));
  if (s.steelGrade) p.set('steelGrade', s.steelGrade);
  if (s.materialCondition) p.set('condition', s.materialCondition);
  if (s.lengthType) p.set('lengthType', s.lengthType);
  if (s.city) p.set('city', s.city);
  if (s.minQuantityTon) p.set('minAvailableTon', String(s.minQuantityTon));
  if (s.maxUnitPriceTry) p.set('maxUnitPrice', String(s.maxUnitPriceTry));
  if (s.hasMillCertificate) p.set('hasMillCertificate', 'true');
  return `/search?${p.toString()}`;
}

function criteriaChips(s: SavedSearch): string[] {
  const chips: string[] = [];
  if (s.diameterMm) chips.push(`Ø${s.diameterMm}`);
  if (s.steelGrade) chips.push(s.steelGrade);
  if (s.materialCondition) chips.push(labelOf(CONDITION_OPTIONS, s.materialCondition));
  if (s.city) chips.push(s.city);
  if (s.minQuantityTon) chips.push(`en az ${s.minQuantityTon} ton`);
  if (s.maxUnitPriceTry) chips.push(`en çok ${s.maxUnitPriceTry} TL`);
  if (s.hasMillCertificate) chips.push('sertifikalı');
  return chips;
}

export function SavedSearchesPage(): JSX.Element {
  const queryClient = useQueryClient();
  const [error, setError] = useState<string | null>(null);
  const query = useQuery({ queryKey: ['saved-searches'], queryFn: fetchSavedSearches });
  const refresh = () => queryClient.invalidateQueries({ queryKey: ['saved-searches'] });

  const toggleMut = useMutation({
    mutationFn: (s: SavedSearch) => patchSavedSearch(s.id, { active: !s.active }),
    onSuccess: refresh,
    onError: (e) => setError(errorMessage(e)),
  });
  const deleteMut = useMutation({
    mutationFn: (id: number) => deleteSavedSearch(id),
    onSuccess: refresh,
    onError: (e) => setError(errorMessage(e)),
  });

  return (
    <Box>
      <PageHeader title="Kayıtlı aramalarım" subtitle="Uyan yeni bir ilan yayınlanınca bildirim alırsınız (en fazla 10 arama)." />
      {error && <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>{error}</Alert>}
      {query.isLoading && <LoadingSpinner />}
      {query.isError && <Alert severity="error">{errorMessage(query.error)}</Alert>}
      {query.data?.length === 0 && (
        <EmptyState title="Henüz kayıtlı aramanız yok" description="Arama sayfasında filtre seçip “Bu aramayı kaydet” deyin."
          action={<Button component={RouterLink} to="/search" variant="contained">Aramaya git</Button>} />
      )}
      <Stack spacing={2}>
        {query.data?.map((s) => (
          <Card key={s.id} variant="outlined" sx={{ opacity: s.active ? 1 : 0.6 }}>
            <CardContent>
              <Stack direction="row" justifyContent="space-between" alignItems="center" flexWrap="wrap" gap={1}>
                <Box>
                  <Typography fontWeight={600}>{s.name}</Typography>
                  <Stack direction="row" flexWrap="wrap" gap={0.5} mt={0.5}>
                    {criteriaChips(s).map((c) => <Chip key={c} size="small" label={c} />)}
                  </Stack>
                </Box>
                <Stack direction="row" alignItems="center" spacing={1}>
                  <Tooltip title={s.active ? 'Bildirim açık' : 'Bildirim kapalı'}>
                    <Switch checked={s.active} onChange={() => toggleMut.mutate(s)} inputProps={{ 'aria-label': 'Aktif' }} />
                  </Tooltip>
                  <Button component={RouterLink} to={searchLink(s)} startIcon={<SearchIcon />}>Çalıştır</Button>
                  <IconButton aria-label="Sil" color="error" onClick={() => deleteMut.mutate(s.id)}><DeleteOutlineIcon /></IconButton>
                </Stack>
              </Stack>
            </CardContent>
          </Card>
        ))}
      </Stack>
    </Box>
  );
}
