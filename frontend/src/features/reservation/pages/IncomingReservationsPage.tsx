import CancelOutlinedIcon from '@mui/icons-material/CancelOutlined';
import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline';
import CloseIcon from '@mui/icons-material/Close';
import HandshakeIcon from '@mui/icons-material/Handshake';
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
  Paper,
  Stack,
  Tab,
  Tabs,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useMemo, useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { ConfirmDialog } from '../../../shared/components/ConfirmDialog';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { StatusTimeline } from '../../../shared/components/StatusTimeline';
import { TonText } from '../../../shared/components/TonText';
import {
  acceptReservation,
  cancelReservation,
  fetchIncomingReservations,
  rejectReservation,
} from '../api';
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

interface ListingGroup {
  listingId: number;
  listingTitle: string;
  diameterMm: number;
  steelGrade: string;
  city: string;
  district: string;
  reservations: ReservationResponse[];
}

/**
 * Satıcının ilanlarına gelen rezervasyonlar (Bölüm 12.4-C):
 * ilana göre gruplu, kabul/ret (gerekçeli), iptal ve ACCEPTED'de "Anlaşma öner" aksiyonu.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-03
 */
export function IncomingReservationsPage(): JSX.Element {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [tab, setTab] = useState<TabKey>('ALL');
  const [page, setPage] = useState(0);
  const [acceptTarget, setAcceptTarget] = useState<ReservationResponse | null>(null);
  const [rejectTarget, setRejectTarget] = useState<ReservationResponse | null>(null);
  const [cancelTarget, setCancelTarget] = useState<ReservationResponse | null>(null);
  const [expandedTimelineId, setExpandedTimelineId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{ severity: 'success' | 'error'; message: string } | null>(null);

  const statusFilter = tab === 'ALL' ? undefined : tab;

  const query = useQuery({
    queryKey: ['reservations', 'incoming', statusFilter ?? 'ALL', page],
    queryFn: () => fetchIncomingReservations({ status: statusFilter, page, size: 20 }),
  });

  const invalidateAll = (updated: ReservationResponse) => {
    void queryClient.invalidateQueries({ queryKey: ['reservations'] });
    void queryClient.invalidateQueries({ queryKey: ['listing', updated.listingId] });
    void queryClient.invalidateQueries({ queryKey: ['audit', 'RESERVATION', updated.id] });
  };

  const acceptMut = useMutation({
    mutationFn: (id: number) => acceptReservation(id),
    onSuccess: (updated) => {
      setAcceptTarget(null);
      setFeedback({
        severity: 'success',
        message: `#${updated.id} numaralı rezervasyon kabul edildi. Şimdi anlaşma önerebilirsiniz.`,
      });
      invalidateAll(updated);
    },
    onError: (err) => {
      setAcceptTarget(null);
      setFeedback({ severity: 'error', message: errorMessage(err, 'Rezervasyon kabul edilemedi.') });
    },
  });

  const rejectMut = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) => rejectReservation(id, { reason }),
    onSuccess: (updated) => {
      setRejectTarget(null);
      setFeedback({
        severity: 'success',
        message: `#${updated.id} numaralı rezervasyon reddedildi ve stok iade edildi.`,
      });
      invalidateAll(updated);
    },
    onError: (err) => {
      setFeedback({ severity: 'error', message: errorMessage(err, 'Rezervasyon reddedilemedi.') });
    },
  });

  const cancelMut = useMutation({
    mutationFn: ({ id, reason }: { id: number; reason: string }) => cancelReservation(id, { reason }),
    onSuccess: (updated) => {
      setCancelTarget(null);
      setFeedback({
        severity: 'success',
        message: `#${updated.id} numaralı rezervasyon iptal edildi ve stok iade edildi.`,
      });
      invalidateAll(updated);
    },
    onError: (err) => {
      setFeedback({ severity: 'error', message: errorMessage(err, 'Rezervasyon iptal edilemedi.') });
    },
  });

  const groups = useMemo<ListingGroup[]>(() => {
    const items = query.data?.content ?? [];
    const byListing = new Map<number, ListingGroup>();
    for (const r of items) {
      let group = byListing.get(r.listingId);
      if (!group) {
        group = {
          listingId: r.listingId,
          listingTitle: r.listingTitle,
          diameterMm: r.diameterMm,
          steelGrade: r.steelGrade,
          city: r.city,
          district: r.district,
          reservations: [],
        };
        byListing.set(r.listingId, group);
      }
      group.reservations.push(r);
    }
    return Array.from(byListing.values());
  }, [query.data]);

  const totalPages = query.data?.totalPages ?? 1;

  return (
    <Box>
      <PageHeader
        title="Gelen Rezervasyonlar"
        subtitle="İlanlarınıza gelen rezervasyon taleplerini inceleyin, onaylayın veya satış anlaşması başlatın."
        actions={
          <Button component={RouterLink} to="/my/listings" variant="outlined">
            İlanlarım
          </Button>
        }
      />

      {feedback && (
        <Alert severity={feedback.severity} sx={{ mb: 2 }} onClose={() => setFeedback(null)}>
          {feedback.message}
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
          {errorMessage(query.error, 'Gelen rezervasyonlar yüklenemedi.')}
        </Alert>
      )}

      {!query.isLoading && !query.isError && groups.length === 0 && (
        <EmptyState
          title="Gelen rezervasyon yok"
          description="Seçili filtreye uygun rezervasyon talebi bulunmuyor."
        />
      )}

      <Stack spacing={3}>
        {groups.map((group) => (
          <Paper key={group.listingId} variant="outlined" sx={{ p: 2 }}>
            <Stack
              direction={{ xs: 'column', sm: 'row' }}
              justifyContent="space-between"
              alignItems={{ xs: 'flex-start', sm: 'center' }}
              spacing={1}
              mb={2}
            >
              <Box>
                <Typography variant="h6" fontWeight={700}>
                  {group.listingTitle}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Ø{group.diameterMm} · {group.steelGrade} · {group.city}/{group.district} ·{' '}
                  {group.reservations.length} talep
                </Typography>
              </Box>
              <Button
                component={RouterLink}
                to={`/listings/${group.listingId}`}
                size="small"
                endIcon={<OpenInNewIcon />}
              >
                İlana Git
              </Button>
            </Stack>

            <Stack spacing={1.5}>
              {group.reservations.map((r) => {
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
                            <Typography variant="subtitle2" fontWeight={700}>
                              #{r.id} · {r.buyerCompanyName ?? r.buyerName}
                            </Typography>
                            <StatusChip status={r.status} />
                            {(r.status === 'PENDING' || r.status === 'ACCEPTED') && (
                              <CountdownBadge expiresAt={r.expiresAt} />
                            )}
                          </Stack>
                          <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
                            Alıcı: {r.buyerName} · Talep: {dayjs(r.createdAt).format('DD.MM.YYYY HH:mm')}
                          </Typography>
                        </Box>

                        <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
                          <Button
                            size="small"
                            variant="text"
                            startIcon={<HistoryIcon />}
                            onClick={() => setExpandedTimelineId(isTimelineOpen ? null : r.id)}
                          >
                            {isTimelineOpen ? 'Gizle' : 'Geçmiş'}
                          </Button>
                          {r.allowedActions.includes('ACCEPT') && (
                            <Button
                              size="small"
                              variant="contained"
                              color="success"
                              startIcon={<CheckCircleOutlineIcon />}
                              onClick={() => setAcceptTarget(r)}
                            >
                              Kabul Et
                            </Button>
                          )}
                          {r.allowedActions.includes('REJECT') && (
                            <Button
                              size="small"
                              variant="outlined"
                              color="error"
                              startIcon={<CloseIcon />}
                              onClick={() => setRejectTarget(r)}
                            >
                              Reddet
                            </Button>
                          )}
                          {r.allowedActions.includes('CREATE_AGREEMENT') && (
                            <Button
                              size="small"
                              variant="contained"
                              startIcon={<HandshakeIcon />}
                              onClick={() => navigate(`/agreements/new?reservationId=${r.id}`)}
                            >
                              Anlaşma öner
                            </Button>
                          )}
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

                      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={{ xs: 1, sm: 4 }}>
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
                      </Stack>

                      {r.buyerNote && (
                        <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                          Alıcı notu: “{r.buyerNote}”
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
          </Paper>
        ))}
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

      <ConfirmDialog
        open={acceptTarget !== null}
        title={`Rezervasyonu Kabul Et (#${acceptTarget?.id ?? ''})`}
        message={
          acceptTarget ? (
            <>
              <strong>{acceptTarget.buyerCompanyName ?? acceptTarget.buyerName}</strong> tarafından talep edilen{' '}
              <strong>
                <TonText value={acceptTarget.quantityTon} />
              </strong>{' '}
              rezervasyonu kabul ediyorsunuz. Kabul sonrası satış anlaşması için 72 saat süre tanınır.
            </>
          ) : (
            ''
          )
        }
        confirmText="Kabul Et"
        loading={acceptMut.isPending}
        onClose={() => setAcceptTarget(null)}
        onConfirm={() => {
          if (acceptTarget) {
            acceptMut.mutate(acceptTarget.id);
          }
        }}
      />

      <ReasonDialog
        open={rejectTarget !== null}
        title={`Rezervasyonu Reddet (#${rejectTarget?.id ?? ''})`}
        description="Ret gerekçesi alıcıya bildirilir ve ayrılan stok ilanın müsait miktarına iade edilir."
        label="Ret gerekçesi"
        confirmText="Reddet"
        loading={rejectMut.isPending}
        onClose={() => setRejectTarget(null)}
        onConfirm={(reason) => {
          if (rejectTarget) {
            rejectMut.mutate({ id: rejectTarget.id, reason });
          }
        }}
      />

      <ReasonDialog
        open={cancelTarget !== null}
        title={`Kabul Edilmiş Rezervasyonu İptal Et (#${cancelTarget?.id ?? ''})`}
        description="İptal durumunda ayrılan stok serbest bırakılır ve alıcı bilgilendirilir."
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
