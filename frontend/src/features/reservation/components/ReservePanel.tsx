import BookmarkAddIcon from '@mui/icons-material/BookmarkAdd';
import {
  Alert,
  Box,
  Button,
  Divider,
  Paper,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link as RouterLink, useLocation } from 'react-router-dom';
import { errorMessage, toApiError } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { MoneyText } from '../../../shared/components/MoneyText';
import { TonText } from '../../../shared/components/TonText';
import type { ListingDetail } from '../../../shared/contracts';
import { applyServerFieldErrors } from '../../../shared/forms';
import { createReservation } from '../api';

interface ReserveFormValues {
  quantityTon: string;
  buyerNote: string;
}

// features/reservation/components/ReservePanel.tsx (Emircan) — props değişmez (Ek E.2).
// AI-assisted: docs/ai-log/emircan.md#AI-emircan-03
export function ReservePanel(props: { listing: ListingDetail; onReserved?: () => void }): JSX.Element {
  const { listing, onReserved } = props;
  const { user, isAuthenticated, hasRole } = useAuth();
  const location = useLocation();
  const queryClient = useQueryClient();

  const availableTon =
    typeof listing.stock.availableTon === 'number'
      ? listing.stock.availableTon
      : Math.max(0, Number((listing.stock.totalTon - listing.stock.reservedTon - listing.stock.soldTon).toFixed(3)));

  const [generalError, setGeneralError] = useState<string | null>(null);
  const [createdId, setCreatedId] = useState<number | null>(null);

  const {
    register,
    handleSubmit,
    watch,
    setError,
    reset,
    formState: { errors },
  } = useForm<ReserveFormValues>({
    defaultValues: {
      quantityTon: String(Math.min(listing.minOrderTon, availableTon) || listing.minOrderTon),
      buyerNote: '',
    },
  });

  const rawQty = Number(watch('quantityTon'));
  const validQty = Number.isFinite(rawQty) && rawQty > 0 ? rawQty : 0;
  const estimatedTotal = validQty * listing.unitPriceTry;

  const refreshListingAndStock = () => {
    void queryClient.invalidateQueries({ queryKey: ['listing', listing.id] });
    void queryClient.invalidateQueries({ queryKey: ['stock', listing.id] });
    void queryClient.invalidateQueries({ queryKey: ['reservations'] });
    onReserved?.();
  };

  const mutation = useMutation({
    mutationFn: (values: ReserveFormValues) =>
      createReservation(listing.id, {
        quantityTon: Number(values.quantityTon),
        buyerNote: values.buyerNote.trim() || undefined,
      }),
    onSuccess: (created) => {
      setGeneralError(null);
      setCreatedId(created.id);
      reset({ quantityTon: String(listing.minOrderTon), buyerNote: '' });
      refreshListingAndStock();
    },
    onError: (err) => {
      setCreatedId(null);
      const apiErr = toApiError(err);
      if (apiErr?.status === 409) {
        // Eşzamanlı stok/durum değişikliğinde güncel stok bilgisini yeniden çek (Bölüm 12.4-C)
        setGeneralError(apiErr.message);
        refreshListingAndStock();
        return;
      }
      if (!applyServerFieldErrors(err, setError)) {
        setGeneralError(errorMessage(err, 'Rezervasyon oluşturulamadı.'));
      }
    },
  });

  const isOwnListing = user !== null && user.id === listing.sellerId;
  const isBuyer = hasRole('BUYER');
  const isReservable = listing.displayStatus === 'AVAILABLE' && availableTon >= listing.minOrderTon;

  const onSubmit = (values: ReserveFormValues) => {
    setGeneralError(null);
    const qty = Number(values.quantityTon);
    if (!Number.isFinite(qty) || qty <= 0) {
      setError('quantityTon', { message: 'Geçerli bir miktar giriniz.' });
      return;
    }
    if (qty < listing.minOrderTon) {
      setError('quantityTon', { message: `Miktar en az ${listing.minOrderTon} ton olmalıdır.` });
      return;
    }
    if (qty > availableTon) {
      setError('quantityTon', { message: `En fazla ${availableTon} ton rezerve edebilirsiniz.` });
      return;
    }
    mutation.mutate(values);
  };

  return (
    <Paper variant="outlined" sx={{ p: 2.5 }}>
      <Typography variant="subtitle1" fontWeight={700} gutterBottom>
        Miktar Rezerve Et
      </Typography>

      <Stack spacing={0.5} mb={2}>
        <Typography variant="body2" color="text.secondary">
          Müsait stok:{' '}
          <Typography component="span" variant="body2" fontWeight={600} color="text.primary">
            <TonText value={availableTon} />
          </Typography>
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Minimum sipariş:{' '}
          <Typography component="span" variant="body2" fontWeight={600} color="text.primary">
            <TonText value={listing.minOrderTon} />
          </Typography>
        </Typography>
      </Stack>

      {createdId !== null && (
        <Alert
          severity="success"
          sx={{ mb: 2 }}
          action={
            <Button component={RouterLink} to="/my/reservations" size="small" color="inherit">
              Görüntüle
            </Button>
          }
        >
          Rezervasyon talebiniz (#{createdId}) oluşturuldu. Satıcı onayı bekleniyor.
        </Alert>
      )}

      {generalError && (
        <Alert severity="warning" sx={{ mb: 2 }} onClose={() => setGeneralError(null)}>
          {generalError}
        </Alert>
      )}

      {!isReservable ? (
        <Alert severity="info">
          {listing.displayStatus === 'SOLD'
            ? 'Bu ilandaki tüm stok satılmıştır.'
            : listing.displayStatus === 'RESERVED' || availableTon < listing.minOrderTon
              ? 'Şu anda minimum sipariş miktarını karşılayacak müsait stok bulunmuyor.'
              : 'Bu ilan şu anda rezervasyona açık değildir.'}
        </Alert>
      ) : !isAuthenticated ? (
        <Stack spacing={1.5}>
          <Alert severity="info">Rezervasyon oluşturmak için alıcı hesabıyla giriş yapmalısınız.</Alert>
          <Button
            component={RouterLink}
            to="/login"
            state={{ from: location.pathname }}
            variant="contained"
            fullWidth
          >
            Giriş Yap
          </Button>
        </Stack>
      ) : isOwnListing ? (
        <Alert severity="info">Kendi ilanınız için rezervasyon oluşturamazsınız.</Alert>
      ) : !isBuyer ? (
        <Alert severity="info">Rezervasyon oluşturmak için Alıcı (BUYER) rolüne sahip olmalısınız.</Alert>
      ) : (
        <Box component="form" noValidate onSubmit={handleSubmit(onSubmit)}>
          <Stack spacing={2}>
            <TextField
              label="Miktar (ton)"
              type="number"
              size="small"
              fullWidth
              inputProps={{
                step: '0.001',
                min: listing.minOrderTon,
                max: availableTon,
              }}
              {...register('quantityTon')}
              error={!!errors.quantityTon}
              helperText={
                errors.quantityTon?.message ??
                `Aralık: ${listing.minOrderTon} – ${availableTon} ton`
              }
              disabled={mutation.isPending}
            />

            <TextField
              label="Satıcıya not (opsiyonel)"
              size="small"
              fullWidth
              multiline
              minRows={2}
              inputProps={{ maxLength: 500 }}
              {...register('buyerNote')}
              error={!!errors.buyerNote}
              helperText={errors.buyerNote?.message}
              disabled={mutation.isPending}
            />

            <Divider />

            <Stack direction="row" justifyContent="space-between" alignItems="center">
              <Typography variant="body2" color="text.secondary">
                Tahmini tutar
              </Typography>
              <Typography variant="subtitle1" fontWeight={700} color="primary.main">
                <MoneyText value={estimatedTotal} />
              </Typography>
            </Stack>

            <Button
              type="submit"
              variant="contained"
              fullWidth
              startIcon={<BookmarkAddIcon />}
              disabled={mutation.isPending}
            >
              {mutation.isPending ? 'Rezerve ediliyor…' : 'Rezerve et'}
            </Button>
          </Stack>
        </Box>
      )}
    </Paper>
  );
}
