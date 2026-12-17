import DescriptionIcon from '@mui/icons-material/Description';
import EditIcon from '@mui/icons-material/Edit';
import {
  Alert,
  Box,
  Button,
  Divider,
  Grid,
  Link,
  Paper,
  Stack,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { ConfirmDialog } from '../../../shared/components/ConfirmDialog';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { StatusChip } from '../../../shared/components/StatusChip';
import { StatusTimeline } from '../../../shared/components/StatusTimeline';
import { CommissionPreview } from '../../commission/components/CommissionPreview';
import { ReservePanel } from '../../reservation/components/ReservePanel';
import {
  deleteListing,
  fetchListingDetail,
  publishListing,
  republishListing,
  withdrawListing,
} from '../api';
import { QuantityBar } from '../components/QuantityBar';
import { SpecTable } from '../components/SpecTable';
import { DISPLAY_STATUS_LABEL } from '../types';

export function ListingDetailPage(): JSX.Element {
  const { id } = useParams<{ id: string }>();
  const listingId = Number(id);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [selectedPhotoIdx, setSelectedPhotoIdx] = useState(0);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['listing', listingId],
    queryFn: () => fetchListingDetail(listingId),
    enabled: Number.isFinite(listingId),
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['listing', listingId] });

  const publishMut = useMutation({
    mutationFn: () => publishListing(listingId),
    onSuccess: refresh,
    onError: () => setActionError('Yayınlama ön şartları sağlanmadı (fotoğraf, sahiplik beyanı, miktar).'),
  });

  const withdrawMut = useMutation({
    mutationFn: () => withdrawListing(listingId),
    onSuccess: refresh,
    onError: () => setActionError('Aktif rezervasyonu olan ilan yayından kaldırılamaz.'),
  });

  const republishMut = useMutation({
    mutationFn: () => republishListing(listingId),
    onSuccess: refresh,
    onError: () => setActionError('Müsait stok olmadığı için yeniden yayınlanamadı.'),
  });

  const deleteMut = useMutation({
    mutationFn: () => deleteListing(listingId),
    onSuccess: () => navigate('/my/listings'),
    onError: () => setActionError('Yalnızca taslak ilanlar silinebilir.'),
  });

  if (query.isLoading) return <LoadingSpinner />;
  if (query.isError || !query.data) {
    return <Alert severity="error">İlan bulunamadı veya görüntüleme yetkiniz yok.</Alert>;
  }

  const detail = query.data;
  const activePhoto = detail.photos[selectedPhotoIdx]?.url ?? detail.coverPhotoUrl ?? '/placeholder-rebar.jpg';
  const minOrderAmount = detail.minOrderTon * detail.unitPriceTry;

  return (
    <Box>
      {actionError && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setActionError(null)}>
          {actionError}
        </Alert>
      )}

      <Grid container spacing={3}>
        <Grid item xs={12} md={8}>
          <Paper variant="outlined" sx={{ overflow: 'hidden', borderRadius: 2, mb: 2 }}>
            <Box
              component="img"
              src={activePhoto}
              alt={detail.title}
              sx={{ width: '100%', height: 380, objectFit: 'cover', display: 'block', bgcolor: 'grey.200' }}
            />
            {detail.photos.length > 1 && (
              <Stack direction="row" spacing={1} p={1.5} overflow="auto">
                {detail.photos.map((photo, idx) => (
                  <Box
                    key={photo.id}
                    component="img"
                    src={photo.url}
                    alt={`Küçük görsel ${idx + 1}`}
                    onClick={() => setSelectedPhotoIdx(idx)}
                    sx={{
                      width: 72,
                      height: 54,
                      objectFit: 'cover',
                      borderRadius: 1,
                      cursor: 'pointer',
                      border: idx === selectedPhotoIdx ? '2px solid' : '1px solid',
                      borderColor: idx === selectedPhotoIdx ? 'primary.main' : 'divider',
                    }}
                  />
                ))}
              </Stack>
            )}
          </Paper>

          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
            <Typography variant="h5" fontWeight={700}>
              {detail.title}
            </Typography>
            <StatusChip
              status={detail.displayStatus}
              label={DISPLAY_STATUS_LABEL[detail.displayStatus]}
            />
          </Stack>
          <Typography variant="body2" color="text.secondary" mb={2}>
            Satıcı: <strong>{detail.sellerCompanyName}</strong> · {detail.city} / {detail.district}
            {detail.addressLine ? ` — ${detail.addressLine}` : ''}
          </Typography>

          <Typography variant="body1" mb={3}>
            {detail.description || 'Satıcı ek açıklama eklememiştir.'}
          </Typography>

          <SpecTable listing={detail} />

          {detail.documents.length > 0 && (
            <Paper variant="outlined" sx={{ p: 2, mt: 2 }}>
              <Typography variant="subtitle1" fontWeight={600} mb={1}>
                Belgeler
              </Typography>
              <Stack spacing={1}>
                {detail.documents.map((doc) => (
                  <Link
                    key={doc.id}
                    href={doc.url}
                    target="_blank"
                    rel="noreferrer"
                    sx={{ display: 'flex', alignItems: 'center', gap: 1 }}
                  >
                    <DescriptionIcon fontSize="small" />
                    {doc.name} ({doc.docType})
                  </Link>
                ))}
              </Stack>
            </Paper>
          )}

          {detail.allowedActions.length > 0 && (
            <Box mt={3}>
              <Typography variant="subtitle1" fontWeight={600} mb={1}>
                Durum Geçmişi
              </Typography>
              <StatusTimeline entityType="LISTING" entityId={detail.id} />
            </Box>
          )}
        </Grid>

        <Grid item xs={12} md={4}>
          <Paper variant="outlined" sx={{ p: 2.5, mb: 2 }}>
            <Typography variant="h4" color="primary.main" fontWeight={700}>
              <MoneyText amount={detail.unitPriceTry} />
              <Typography component="span" variant="body2" color="text.secondary">
                {' '}
                / ton
              </Typography>
            </Typography>
            <Divider sx={{ my: 2 }} />
            <QuantityBar stock={detail.stock} />
            <Divider sx={{ my: 2 }} />
            <CommissionPreview amount={minOrderAmount} />
          </Paper>

          <Box mb={2}>
            <ReservePanel listing={detail} onReserved={refresh} />
          </Box>

          {detail.allowedActions.length > 0 && (
            <Paper variant="outlined" sx={{ p: 2 }}>
              <Typography variant="subtitle2" fontWeight={600} mb={1.5}>
                Satıcı İşlemleri
              </Typography>
              <Stack spacing={1}>
                {detail.allowedActions.includes('EDIT') && (
                  <Button
                    component={RouterLink}
                    to={`/listings/${detail.id}/edit`}
                    variant="outlined"
                    startIcon={<EditIcon />}
                  >
                    Düzenle
                  </Button>
                )}
                {detail.allowedActions.includes('PUBLISH') && (
                  <Button variant="contained" onClick={() => publishMut.mutate()}>
                    Yayınla
                  </Button>
                )}
                {detail.allowedActions.includes('WITHDRAW') && (
                  <Button variant="outlined" color="warning" onClick={() => withdrawMut.mutate()}>
                    Yayından Kaldır
                  </Button>
                )}
                {detail.allowedActions.includes('REPUBLISH') && (
                  <Button variant="contained" onClick={() => republishMut.mutate()}>
                    Yeniden Yayınla
                  </Button>
                )}
                {detail.allowedActions.includes('DELETE') && (
                  <Button variant="outlined" color="error" onClick={() => setConfirmDelete(true)}>
                    Taslağı Sil
                  </Button>
                )}
              </Stack>
            </Paper>
          )}
        </Grid>
      </Grid>

      <ConfirmDialog
        open={confirmDelete}
        title="Taslak ilanı sil"
        description="Bu taslak ilan kalıcı olarak silinecek. Devam etmek istiyor musunuz?"
        onCancel={() => setConfirmDelete(false)}
        onConfirm={() => {
          setConfirmDelete(false);
          deleteMut.mutate();
        }}
      />
    </Box>
  );
}
