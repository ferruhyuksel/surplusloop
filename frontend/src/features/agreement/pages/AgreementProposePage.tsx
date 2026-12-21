import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Select,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useMutation, useQuery } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { TonText } from '../../../shared/components/TonText';
import { CommissionPreview } from '../../commission/components/CommissionPreview';
import { fetchReservationForAgreement, proposeAgreement } from '../api';
import type { DeliveryMethod } from '../types';

export function AgreementProposePage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const reservationId = Number(searchParams.get('reservationId'));

  const [unitPriceTry, setUnitPriceTry] = useState<string>('');
  const [deliveryMethod, setDeliveryMethod] = useState<DeliveryMethod>('SELLER_DELIVERS');
  const [deliveryAddress, setDeliveryAddress] = useState<string>('');
  const [plannedDeliveryDate, setPlannedDeliveryDate] = useState<string>(
    dayjs().add(3, 'day').format('YYYY-MM-DD'),
  );
  const [terms, setTerms] = useState<string>('');
  const [formError, setFormError] = useState<string | null>(null);

  const reservationQuery = useQuery({
    queryKey: ['reservation-for-agreement', reservationId],
    queryFn: () => fetchReservationForAgreement(reservationId),
    enabled: Number.isFinite(reservationId) && reservationId > 0,
  });

  useEffect(() => {
    if (reservationQuery.data && unitPriceTry === '') {
      setUnitPriceTry(String(reservationQuery.data.unitPriceSnapshot));
    }
  }, [reservationQuery.data, unitPriceTry]);

  const mutation = useMutation({
    mutationFn: () =>
      proposeAgreement(reservationId, {
        unitPriceTry: Number(unitPriceTry),
        deliveryMethod,
        deliveryAddress: deliveryMethod === 'SELLER_DELIVERS' ? deliveryAddress : undefined,
        plannedDeliveryDate,
        terms: terms.trim() || undefined,
      }),
    onSuccess: (created) => {
      navigate(`/agreements/${created.id}`);
    },
    onError: (err) => {
      setFormError(errorMessage(err, 'Anlaşma önerisi oluşturulamadı.'));
    },
  });

  if (!Number.isFinite(reservationId) || reservationId <= 0) {
    return <Alert severity="warning">Geçerli bir rezervasyon ID bulunamadı.</Alert>;
  }

  if (reservationQuery.isLoading) return <LoadingSpinner />;
  if (reservationQuery.isError || !reservationQuery.data) {
    return (
      <Alert severity="error">
        {errorMessage(reservationQuery.error, 'Rezervasyon bilgisi yüklenemedi.')}
      </Alert>
    );
  }

  const reservation = reservationQuery.data;
  const totalAmount = reservation.quantityTon * Number(unitPriceTry || 0);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    mutation.mutate();
  };

  return (
    <Box>
      <PageHeader
        title="Satış Anlaşması Öner"
        subtitle={`Rezervasyon #${reservation.id} için satış koşullarını belirleyin.`}
      />

      <Grid container spacing={3}>
        <Grid item xs={12} md={7}>
          <Card variant="outlined">
            <CardContent>
              {formError && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {formError}
                </Alert>
              )}

              <Box component="form" onSubmit={handleSubmit}>
                <Stack spacing={2}>
                  <TextField
                    label="Birim fiyat (TL/ton)"
                    type="number"
                    inputProps={{ step: '0.01', min: '0.01' }}
                    value={unitPriceTry}
                    onChange={(e) => setUnitPriceTry(e.target.value)}
                    required
                  />

                  <FormControl fullWidth>
                    <InputLabel>Teslim Yöntemi</InputLabel>
                    <Select
                      value={deliveryMethod}
                      label="Teslim Yöntemi"
                      onChange={(e) => setDeliveryMethod(e.target.value as DeliveryMethod)}
                    >
                      <MenuItem value="SELLER_DELIVERS">Satıcı teslim eder</MenuItem>
                      <MenuItem value="BUYER_PICKUP">Alıcı depodan teslim alır</MenuItem>
                    </Select>
                  </FormControl>

                  {deliveryMethod === 'SELLER_DELIVERS' && (
                    <TextField
                      label="Teslimat adresi"
                      value={deliveryAddress}
                      onChange={(e) => setDeliveryAddress(e.target.value)}
                      required
                    />
                  )}

                  <TextField
                    label="Planlanan teslimat tarihi"
                    type="date"
                    InputLabelProps={{ shrink: true }}
                    value={plannedDeliveryDate}
                    onChange={(e) => setPlannedDeliveryDate(e.target.value)}
                    required
                  />

                  <TextField
                    label="Ek şartlar (opsiyonel)"
                    multiline
                    rows={3}
                    value={terms}
                    onChange={(e) => setTerms(e.target.value)}
                  />

                  <Button type="submit" variant="contained" disabled={mutation.isPending}>
                    {mutation.isPending ? 'Gönderiliyor...' : 'Anlaşma Önerisini Gönder'}
                  </Button>
                </Stack>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={5}>
          <Card variant="outlined">
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Özet
              </Typography>
              <Stack spacing={1}>
                <Typography variant="body2">
                  <strong>Miktar:</strong> <TonText value={reservation.quantityTon} />
                </Typography>
                <Typography variant="body2">
                  <strong>Toplam Tutar:</strong> <MoneyText value={totalAmount} />
                </Typography>
                <CommissionPreview amount={totalAmount} />
              </Stack>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
}
