import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Paper,
  Select,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { errorMessage } from '../../../shared/api/client';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import {
  createCommissionConfig,
  fetchCommissionConfigOverview,
  fetchCommissionRecords,
} from '../api';
import { CommissionPreview } from '../components/CommissionPreview';
import type {
  CommissionPayer,
  CommissionRecordStatus,
  CommissionStrategyType,
  CommissionTier,
} from '../types';

const STRATEGY_LABELS: Record<CommissionStrategyType, string> = {
  PERCENTAGE: 'Yüzde',
  TIERED: 'Dilimli',
  FIXED_PLUS_PERCENTAGE: 'Sabit + Yüzde',
};

const PAYER_LABELS: Record<CommissionPayer, string> = {
  SELLER: 'Satıcı',
  BUYER: 'Alıcı',
  SPLIT: 'Ortak',
};

const DEFAULT_TIERS: CommissionTier[] = [
  { upTo: 100000, rate: 0.04 },
  { upTo: 500000, rate: 0.03 },
  { upTo: null, rate: 0.02 },
];

export function AdminCommissionPage() {
  const queryClient = useQueryClient();
  const [strategyType, setStrategyType] = useState<CommissionStrategyType>('PERCENTAGE');
  const [payer, setPayer] = useState<CommissionPayer>('SELLER');
  const [rate, setRate] = useState<string>('0.03');
  const [fixed, setFixed] = useState<string>('250');
  const [tiers, setTiers] = useState<CommissionTier[]>(DEFAULT_TIERS);
  const [previewAmount, setPreviewAmount] = useState<string>('100000');
  const [statusFilter, setStatusFilter] = useState<CommissionRecordStatus | 'ALL'>('ALL');
  const [formError, setFormError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  const overviewQuery = useQuery({
    queryKey: ['admin-commission-overview'],
    queryFn: fetchCommissionConfigOverview,
  });

  const recordsQuery = useQuery({
    queryKey: ['admin-commission-records', statusFilter],
    queryFn: () => fetchCommissionRecords(statusFilter === 'ALL' ? undefined : statusFilter),
  });

  const mutation = useMutation({
    mutationFn: createCommissionConfig,
    onSuccess: () => {
      setFormError(null);
      setSuccessMsg('Yeni komisyon politikası aktif edildi. Geçmiş işlemler etkilenmedi.');
      void queryClient.invalidateQueries({ queryKey: ['admin-commission-overview'] });
      void queryClient.invalidateQueries({ queryKey: ['commission-preview'] });
    },
    onError: (err) => {
      setSuccessMsg(null);
      setFormError(errorMessage(err, 'Komisyon ayarı kaydedilemedi.'));
    },
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError(null);
    setSuccessMsg(null);

    let parameters: Record<string, unknown>;
    if (strategyType === 'PERCENTAGE') {
      parameters = { rate: Number(rate) };
    } else if (strategyType === 'FIXED_PLUS_PERCENTAGE') {
      parameters = { fixed: Number(fixed), rate: Number(rate) };
    } else {
      parameters = { tiers };
    }

    mutation.mutate({ strategyType, payer, parameters });
  };

  const updateTier = (index: number, field: 'upTo' | 'rate', rawValue: string) => {
    setTiers((prev) =>
      prev.map((tier, i) => {
        if (i !== index) return tier;
        if (field === 'upTo') {
          return { ...tier, upTo: rawValue === '' ? null : Number(rawValue) };
        }
        return { ...tier, rate: Number(rawValue) };
      }),
    );
  };

  return (
    <Box>
      <PageHeader
        title="Komisyon Yönetimi"
        subtitle="Platform komisyon stratejisini yapılandırın ve işlem kayıtlarını inceleyin."
      />

      {overviewQuery.isLoading && <LoadingSpinner />}
      {overviewQuery.isError && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {errorMessage(overviewQuery.error, 'Komisyon ayarları yüklenemedi.')}
        </Alert>
      )}

      {overviewQuery.data && (
        <Grid container spacing={3} sx={{ mb: 4 }}>
          <Grid item xs={12} md={5}>
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Aktif Komisyon Ayarı
                </Typography>
                <Stack spacing={1}>
                  <Typography variant="body2">
                    <strong>Strateji:</strong> {STRATEGY_LABELS[overviewQuery.data.active.strategyType]}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Ödeyen:</strong> {PAYER_LABELS[overviewQuery.data.active.payer]}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Parametreler:</strong> <code>{overviewQuery.data.active.parametersJson}</code>
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    Geçerlilik başlangıcı:{' '}
                    {dayjs(overviewQuery.data.active.validFrom).format('DD.MM.YYYY HH:mm')}
                  </Typography>
                </Stack>

                <Box sx={{ mt: 3, pt: 2, borderTop: '1px solid', borderColor: 'divider' }}>
                  <Typography variant="subtitle2" gutterBottom>
                    Canlı Önizleme Hesaplayıcı
                  </Typography>
                  <TextField
                    label="Örnek işlem tutarı (TL)"
                    type="number"
                    size="small"
                    fullWidth
                    value={previewAmount}
                    onChange={(e) => setPreviewAmount(e.target.value)}
                  />
                  <CommissionPreview amount={Number(previewAmount)} />
                </Box>
              </CardContent>
            </Card>
          </Grid>

          <Grid item xs={12} md={7}>
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Yeni Komisyon Stratejisi Tanımla
                </Typography>
                {formError && (
                  <Alert severity="error" sx={{ mb: 2 }}>
                    {formError}
                  </Alert>
                )}
                {successMsg && (
                  <Alert severity="success" sx={{ mb: 2 }}>
                    {successMsg}
                  </Alert>
                )}

                <Box component="form" onSubmit={handleSubmit}>
                  <Stack spacing={2}>
                    <Grid container spacing={2}>
                      <Grid item xs={12} sm={6}>
                        <FormControl fullWidth size="small">
                          <InputLabel>Strateji</InputLabel>
                          <Select
                            value={strategyType}
                            label="Strateji"
                            onChange={(e) => setStrategyType(e.target.value as CommissionStrategyType)}
                          >
                            <MenuItem value="PERCENTAGE">Yüzde (PERCENTAGE)</MenuItem>
                            <MenuItem value="TIERED">Dilimli (TIERED)</MenuItem>
                            <MenuItem value="FIXED_PLUS_PERCENTAGE">Sabit + Yüzde</MenuItem>
                          </Select>
                        </FormControl>
                      </Grid>
                      <Grid item xs={12} sm={6}>
                        <FormControl fullWidth size="small">
                          <InputLabel>Ödeyen Taraf</InputLabel>
                          <Select
                            value={payer}
                            label="Ödeyen Taraf"
                            onChange={(e) => setPayer(e.target.value as CommissionPayer)}
                          >
                            <MenuItem value="SELLER">Satıcı</MenuItem>
                            <MenuItem value="BUYER">Alıcı</MenuItem>
                            <MenuItem value="SPLIT">Ortak</MenuItem>
                          </Select>
                        </FormControl>
                      </Grid>
                    </Grid>

                    {strategyType === 'PERCENTAGE' && (
                      <TextField
                        label="Oran (ör. 0.03 = %3, maks 0.20)"
                        type="number"
                        inputProps={{ step: '0.001', min: '0', max: '0.2' }}
                        size="small"
                        value={rate}
                        onChange={(e) => setRate(e.target.value)}
                        required
                      />
                    )}

                    {strategyType === 'FIXED_PLUS_PERCENTAGE' && (
                      <Grid container spacing={2}>
                        <Grid item xs={12} sm={6}>
                          <TextField
                            label="Sabit tutar (TL)"
                            type="number"
                            inputProps={{ step: '1', min: '0' }}
                            size="small"
                            fullWidth
                            value={fixed}
                            onChange={(e) => setFixed(e.target.value)}
                            required
                          />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                          <TextField
                            label="Oran (ör. 0.015)"
                            type="number"
                            inputProps={{ step: '0.001', min: '0', max: '0.2' }}
                            size="small"
                            fullWidth
                            value={rate}
                            onChange={(e) => setRate(e.target.value)}
                            required
                          />
                        </Grid>
                      </Grid>
                    )}

                    {strategyType === 'TIERED' && (
                      <Stack spacing={1.5}>
                        <Typography variant="caption" color="text.secondary">
                          Dilimler artan sırada olmalı, son dilimin üst sınırı boş (sınırsız) bırakılmalıdır.
                        </Typography>
                        {tiers.map((tier, idx) => (
                          <Grid container spacing={1.5} key={idx}>
                            <Grid item xs={6}>
                              <TextField
                                label={idx === tiers.length - 1 ? 'Üst sınır (sınırsız)' : 'Üst sınır (TL)'}
                                type="number"
                                size="small"
                                fullWidth
                                disabled={idx === tiers.length - 1}
                                value={tier.upTo ?? ''}
                                onChange={(e) => updateTier(idx, 'upTo', e.target.value)}
                              />
                            </Grid>
                            <Grid item xs={6}>
                              <TextField
                                label="Oran (ör. 0.04)"
                                type="number"
                                inputProps={{ step: '0.001', min: '0', max: '0.2' }}
                                size="small"
                                fullWidth
                                value={tier.rate}
                                onChange={(e) => updateTier(idx, 'rate', e.target.value)}
                              />
                            </Grid>
                          </Grid>
                        ))}
                      </Stack>
                    )}

                    <Button type="submit" variant="contained" disabled={mutation.isPending}>
                      {mutation.isPending ? 'Kaydediliyor...' : 'Yeni Ayarı Aktif Et'}
                    </Button>
                  </Stack>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}

      {overviewQuery.data && (
        <Box sx={{ mb: 4 }}>
          <Typography variant="h6" gutterBottom>
            Geçmiş Ayarlar
          </Typography>
          <TableContainer component={Paper} variant="outlined">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Tarih</TableCell>
                  <TableCell>Strateji</TableCell>
                  <TableCell>Ödeyen</TableCell>
                  <TableCell>Parametreler</TableCell>
                  <TableCell>Durum</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {overviewQuery.data.history.map((cfg) => (
                  <TableRow key={cfg.id}>
                    <TableCell>{dayjs(cfg.validFrom).format('DD.MM.YYYY HH:mm')}</TableCell>
                    <TableCell>{STRATEGY_LABELS[cfg.strategyType]}</TableCell>
                    <TableCell>{PAYER_LABELS[cfg.payer]}</TableCell>
                    <TableCell>
                      <code>{cfg.parametersJson}</code>
                    </TableCell>
                    <TableCell>
                      <Chip
                        size="small"
                        label={cfg.active ? 'Aktif' : 'Pasif'}
                        color={cfg.active ? 'success' : 'default'}
                      />
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Box>
      )}

      <Box>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Typography variant="h6">Komisyon Kayıtları</Typography>
          <FormControl size="small" sx={{ minWidth: 160 }}>
            <InputLabel>Durum</InputLabel>
            <Select
              value={statusFilter}
              label="Durum"
              onChange={(e) => setStatusFilter(e.target.value as CommissionRecordStatus | 'ALL')}
            >
              <MenuItem value="ALL">Tümü</MenuItem>
              <MenuItem value="ESTIMATED">Tahmini (ESTIMATED)</MenuItem>
              <MenuItem value="FINAL">Kesinleşti (FINAL)</MenuItem>
              <MenuItem value="VOIDED">İptal (VOIDED)</MenuItem>
            </Select>
          </FormControl>
        </Box>

        {recordsQuery.isLoading && <LoadingSpinner />}
        {recordsQuery.isError && (
          <Alert severity="error">
            {errorMessage(recordsQuery.error, 'Komisyon kayıtları yüklenemedi.')}
          </Alert>
        )}
        {recordsQuery.data && (
          <TableContainer component={Paper} variant="outlined">
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Anlaşma #</TableCell>
                  <TableCell>İşlem Tutarı</TableCell>
                  <TableCell>Komisyon</TableCell>
                  <TableCell>Strateji</TableCell>
                  <TableCell>Durum</TableCell>
                  <TableCell>Tarih</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {recordsQuery.data.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={6} align="center">
                      Kayıt bulunamadı.
                    </TableCell>
                  </TableRow>
                ) : (
                  recordsQuery.data.map((rec) => (
                    <TableRow key={rec.id}>
                      <TableCell>#{rec.agreementId}</TableCell>
                      <TableCell>
                        <MoneyText value={rec.baseAmountTry} />
                      </TableCell>
                      <TableCell>
                        <MoneyText value={rec.commissionAmountTry} />
                      </TableCell>
                      <TableCell>{STRATEGY_LABELS[rec.strategyType]}</TableCell>
                      <TableCell>
                        <StatusChip status={rec.status} />
                      </TableCell>
                      <TableCell>{dayjs(rec.calculatedAt).format('DD.MM.YYYY HH:mm')}</TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Box>
    </Box>
  );
}
