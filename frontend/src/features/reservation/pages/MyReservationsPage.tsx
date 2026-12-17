import CancelOutlinedIcon from '@mui/icons-material/CancelOutlined';
import HistoryIcon from '@mui/icons-material/History';
import OpenInNewIcon from '@mui/icons-material/OpenInNew';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Collapse,
  Divider,
  Pagination,
  Stack,
  Tab,
  Tabs,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { StatusTimeline } from '../../../shared/components/StatusTimeline';
import { TonText } from '../../../shared/components/TonText';
import { cancelReservation, fetchMyReservations } from '../api';
import { CountdownBadge } from '../components/CountdownBadge';
import { ReasonDialog } from '../components/ReasonDialog';
import type { ReservationResponse, ReservationStatus } from '../types';

type TabKey = 'ALL' | ReservationStatus;

const STATUS_TABS: { key: TabKey; label: string }[] = [
  { key: 'ALL', label: 'Tümü' },
  { key: 'PENDING', label: 'Onay bekliyor' },
  { key: 'ACCEPTED', label: 'Kabul edildi' },
  { key: 'CONVERTED', label: 'Anlaşmaya dönüştü' },
  { key: 'REJECTED', label: 'Reddedildi' },
  { key: 'CANCELLED', label: 'İptal edildi' },
  { key: 'EXPIRED', label: 'Süresi doldu' },
];

/**
 * Alıcının kendi rezervasyonları (Bölüm 12.4-C: sekmeler, canlı geri sayım, iptal).
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-03
 */
export function MyReservationsPage(): JSX.Element {
  const queryClient = useQueryClient();
  const [tab, setTab] = useState<TabKey>('ALL');
  const [page, setPage] = useState(0);
  const [cancelTarget, setCancelTarget] = useState<ReservationResponse | null>(null);
  const [expandedTimelineId, setExpandedTimelineId] = useState<number | null>(null);
  const [actionFeedback, setActionFeedback] = useState<{ severity: 'success' | 'error'; message: string } | null>(null);

  const statusFilter = tab === 'ALL' ? undefined : tab;

  const query = useQuery({
    queryKey: ['reservations', 'mine', statusFilter ?? 'ALL', page],
    queryFn: () => fetchMyReservations({ status: statusFilter, page, size: 10 }),
  });

  const cancelMut = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) => cancelReservation(id, { reason }),
    onSuccess: (updated) => {
      setCancelTarget(null);
      setActionFeedback({
        severity: 'success',
        message: `#${updated.id} numaralı rezervasyon iptal edildi ve stok serbest bırakıldı.`,
      });
      void queryClient.invalidateQueries({ queryKey: ['reservations'] });
      void queryClient.invalidateQueries({ queryKey: ['listing', updated.listingId] });
      void queryClient.invalidateQueries({ queryKey: ['audit', 'RESERVATION', updated.id] });
    },
    onError: (err) => {
      setActionFeedback({
        severity: 'error',
        message: errorMessage(err, 'Rezervasyon iptal edilemedi.'),
      });
    },
  });

  const items = query.data?.content ?? [];
  const totalPages = query.data?.totalPages ?? 1;

  return (
    <Box>
      <PageHeader
        title="Rezervasyonlarım"
        subtitle="Oluşturduğunuz malzeme rezervasyonlarını, kalan sürelerini ve durum geçmişini takip edin."
        actions={
          <Button component={RouterLink} to="/search" variant="outlined">
            İlan Ara
          </Button>
        }
      />

      {actionFeedback && (
        <Alert
          severity={actionFeedback.severity}
          sx={{ mb: 2 }}
          onClose={() => setActionFeedback(null)}
        >
          {actionFeedback.message}
        </Alert>
      )}

      <Box sx={{ borderBottom: 1, borderColor: 'divider', mb: 3 }}>
        <Tabs
          value={tab}
          onChange={(_e, next: TabKey) => {
            setTab(next);
            setPage(0);
          }}
          variant="scrollable"
          scrollButtons="auto"
        >
          {STATUS_TABS.map((t) => (
            <Tab key={t.key} value={t.key} label={t.label} />
          ))}
        </Tabs>
      </Box>

      {query.isLoading && <LoadingSpinner />}

      {query.isError && (
        <Alert severity="error">
          {errorMessage(query.error, 'Rezervasyonlar yüklenirken bir hata oluştu.')}
        </Alert>
      )}

      {!query.isLoading && !query.isError && items.length === 0 && (
        <EmptyState
          title="Rezervasyon bulunamadı"
          description="Seçili filtrede rezervasyonunuz yok. İlan arayarak yeni bir rezervasyon oluşturabilirsiniz."
          action={
            <Button component={RouterLink} to="/search" variant="contained">
              İlanlara Göz At
            </Button>
          }
        />
      )}

      <Stack spacing={2}>
        {items.map((r) => {
          const isTimelineOpen = expandedTimelineId === r.id;
          return (
            <Card key={r.id} variant="outlined">
              <CardContent>
                <Stack
                  direction={{ xs: 'column', md: 'row' }}
                  justifyContent="space-between"
                  alignItems={{ xs: 'flex-start', md: 'center' }}
                  spacing={1.5}
                >
                  <Box>
                    <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
                      <Typography variant="subtitle1" fontWeight={700}>
                        #{r.id} · {r.listingTitle}
                      </Typography>
                      <StatusChip status={r.status} />
                      {(r.status === 'PENDING' || r.status === 'ACCEPTED') && (
                        <CountdownBadge expiresAt={r.expiresAt} />
                      )}
                    </Stack>
                    <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
                      Ø{r.diameterMm} · {r.steelGrade} · {r.city}/{r.district} · Satıcı:{' '}
                      <strong>{r.sellerCompanyName ?? r.sellerName}</strong>
                    </Typography>
                  </Box>

                  <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
                    <Button
                      component={RouterLink}
                      to={`/listings/${r.listingId}`}
                      size="small"
                      variant="outlined"
                      endIcon={<OpenInNewIcon />}
                    >
                      İlanı Gör
                    </Button>
                    <Button
                      size="small"
                      variant="text"
                      startIcon={<HistoryIcon />}
                      onClick={() => setExpandedTimelineId(isTimelineOpen ? null : r.id)}
                    >
                      {isTimelineOpen ? 'Geçmişi Gizle' : 'Durum Geçmişi'}
                    </Button>
                    {r.allowedActions.includes('CANCEL') && (
                      <Button
                        size="small"
                        variant="outlined"
                        color="error"
                        startIcon={<CancelOutlinedIcon />}
                        onClick={() => setCancelTarget(r)}
                      >
                        İptal Et
                      </Button>
                    )}
                  </Stack>
                </Stack>

                <Divider sx={{ my: 1.5 }} />

                <Stack direction={{ xs: 'column', sm: 'row' }} spacing={{ xs: 1, sm: 4 }} flexWrap="wrap">
                  <Typography variant="body2">
                    Miktar:{' '}
                    <strong>
                      <TonText value={r.quantityTon} />
                    </strong>
                  </Typography>
                  <Typography variant="body2">
                    Birim fiyat:{' '}
                    <strong>
                      <MoneyText value={r.unitPriceSnapshot} /> / ton
                    </strong>
                  </Typography>
                  <Typography variant="body2">
                    Toplam:{' '}
                    <strong>
                      <MoneyText value={r.totalAmountTry} />
                    </strong>
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Oluşturma: {dayjs(r.createdAt).format('DD.MM.YYYY HH:mm')}
                  </Typography>
                </Stack>

                {r.buyerNote && (
                  <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                    Notunuz: “{r.buyerNote}”
                  </Typography>
                )}

                {r.decisionReason && (
                  <Alert severity={r.status === 'REJECTED' ? 'error' : 'info'} sx={{ mt: 1.5 }}>
                    Gerekçe: {r.decisionReason}
                  </Alert>
                )}

                <Collapse in={isTimelineOpen} unmountOnExit>
                  <Box sx={{ mt: 2 }}>
                    <StatusTimeline entityType="RESERVATION" entityId={r.id} />
                  </Box>
                </Collapse>
              </CardContent>
            </Card>
          );
        })}
      </Stack>

      {totalPages > 1 && (
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 3 }}>
          <Pagination
            count={totalPages}
            page={page + 1}
            onChange={(_e, value) => setPage(value - 1)}
            color="primary"
          />
        </Box>
      )}

      <ReasonDialog
        open={cancelTarget !== null}
        title={`Rezervasyonu İptal Et (#${cancelTarget?.id ?? ''})`}
        description="Bu rezervasyonu iptal ettiğinizde ayrılan miktar derhal ilanın müsait stoğuna iade edilir."
        label="İptal gerekçesi"
        confirmText="İptal Et"
        loading={cancelMut.isPending}
        onClose={() => setCancelTarget(null)}
        onConfirm={(reason) => {
          if (cancelTarget) {
            cancelMut.mutate({ id: cancelTarget.id, reason });
          }
        }}
      />
    </Box>
  );
}
