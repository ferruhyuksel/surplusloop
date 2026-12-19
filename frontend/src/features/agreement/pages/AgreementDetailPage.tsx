import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid,
  Link,
  Stack,
  Step,
  StepLabel,
  Stepper,
  TextField,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { FileUploadButton } from '../../../shared/components/FileUploadButton';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { StatusTimeline } from '../../../shared/components/StatusTimeline';
import { TonText } from '../../../shared/components/TonText';
import {
  cancelAgreement,
  completeAgreement,
  confirmAgreement,
  fetchAgreementById,
  recordAgreementDelivery,
  scheduleAgreementDelivery,
  uploadProofFile,
} from '../api';
import type { AgreementStatus } from '../types';

const STEPS: { status: AgreementStatus; label: string }[] = [
  { status: 'PROPOSED', label: 'Önerildi' },
  { status: 'AGREED', label: 'Anlaşıldı' },
  { status: 'DELIVERY_SCHEDULED', label: 'Teslimat Planlandı' },
  { status: 'DELIVERED', label: 'Teslim Edildi' },
  { status: 'COMPLETED', label: 'Tamamlandı' },
];

export function AgreementDetailPage() {
  const { id } = useParams();
  const agreementId = Number(id);
  const queryClient = useQueryClient();

  const [actionError, setActionError] = useState<string | null>(null);
  const [scheduleOpen, setScheduleOpen] = useState(false);
  const [deliverOpen, setDeliverOpen] = useState(false);
  const [cancelOpen, setCancelOpen] = useState(false);

  const [scheduledDate, setScheduledDate] = useState(dayjs().add(2, 'day').format('YYYY-MM-DD'));
  const [carrierName, setCarrierName] = useState('');
  const [vehiclePlate, setVehiclePlate] = useState('');

  const [receiverName, setReceiverName] = useState('');
  const [deliveryNotes, setDeliveryNotes] = useState('');
  const [proofFileId, setProofFileId] = useState<number | null>(null);
  const [proofFileName, setProofFileName] = useState<string | null>(null);
  const [uploading, setUploading] = useState(false);

  const [cancelReason, setCancelReason] = useState('');

  const query = useQuery({
    queryKey: ['agreement', agreementId],
    queryFn: () => fetchAgreementById(agreementId),
    enabled: Number.isFinite(agreementId) && agreementId > 0,
  });

  const refresh = () => {
    setActionError(null);
    void queryClient.invalidateQueries({ queryKey: ['agreement', agreementId] });
    void queryClient.invalidateQueries({ queryKey: ['audit'] });
  };

  const confirmMutation = useMutation({
    mutationFn: () => confirmAgreement(agreementId),
    onSuccess: refresh,
    onError: (err) => setActionError(errorMessage(err, 'Anlaşma onaylanamadı.')),
  });

  const scheduleMutation = useMutation({
    mutationFn: () =>
      scheduleAgreementDelivery(agreementId, { scheduledDate, carrierName, vehiclePlate }),
    onSuccess: () => {
      setScheduleOpen(false);
      refresh();
    },
    onError: (err) => setActionError(errorMessage(err, 'Teslimat planlanamadı.')),
  });

  const deliverMutation = useMutation({
    mutationFn: () =>
      recordAgreementDelivery(agreementId, {
        deliveredQuantityTon: query.data?.quantityTon ?? 0,
        receiverName,
        proofFileId: proofFileId ?? 0,
        notes: deliveryNotes.trim() || undefined,
      }),
    onSuccess: () => {
      setDeliverOpen(false);
      refresh();
    },
    onError: (err) => setActionError(errorMessage(err, 'Teslimat kaydedilemedi.')),
  });

  const completeMutation = useMutation({
    mutationFn: () => completeAgreement(agreementId),
    onSuccess: refresh,
    onError: (err) => setActionError(errorMessage(err, 'İşlem tamamlanamadı.')),
  });

  const cancelMutation = useMutation({
    mutationFn: () => cancelAgreement(agreementId, cancelReason),
    onSuccess: () => {
      setCancelOpen(false);
      refresh();
    },
    onError: (err) => setActionError(errorMessage(err, 'Anlaşma iptal edilemedi.')),
  });

  const handleFileSelected = async (file: File) => {
    setActionError(null);
    setUploading(true);
    try {
      const uploaded = await uploadProofFile(file);
      setProofFileId(uploaded.id);
      setProofFileName(uploaded.originalName);
    } catch (err) {
      setActionError(errorMessage(err, 'Kanıt dosyası yüklenemedi.'));
    } finally {
      setUploading(false);
    }
  };

  if (query.isLoading) return <LoadingSpinner />;
  if (query.isError || !query.data) {
    return (
      <Alert severity="error">
        {errorMessage(query.error, 'Anlaşma bilgileri yüklenemedi.')}
      </Alert>
    );
  }

  const agreement = query.data;
  const activeStep = STEPS.findIndex((s) => s.status === agreement.status);
  const can = (action: string) => agreement.allowedActions.includes(action as never);

  return (
    <Box>
      <PageHeader
        title={`Satış Anlaşması #${agreement.id}`}
        subtitle={agreement.listingTitle}
        actions={<StatusChip status={agreement.status} size="medium" />}
      />

      {actionError && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {actionError}
        </Alert>
      )}

      {agreement.status === 'CANCELLED' ? (
        <Alert severity="warning" sx={{ mb: 3 }}>
          Bu anlaşma iptal edildi. Gerekçe: {agreement.cancelReason ?? 'Belirtilmedi'}
        </Alert>
      ) : (
        <Card variant="outlined" sx={{ mb: 3 }}>
          <CardContent>
            <Stepper activeStep={activeStep === -1 ? 0 : activeStep} alternativeLabel>
              {STEPS.map((step) => (
                <Step key={step.status} completed={activeStep > STEPS.indexOf(step) || agreement.status === 'COMPLETED'}>
                  <StepLabel>{step.label}</StepLabel>
                </Step>
              ))}
            </Stepper>
          </CardContent>
        </Card>
      )}

      {agreement.allowedActions.length > 0 && (
        <Stack direction="row" spacing={1.5} sx={{ mb: 3, flexWrap: 'wrap' }}>
          {can('CONFIRM') && (
            <Button
              variant="contained"
              color="primary"
              onClick={() => confirmMutation.mutate()}
              disabled={confirmMutation.isPending}
            >
              Anlaşmayı Onayla
            </Button>
          )}
          {can('SCHEDULE_DELIVERY') && (
            <Button variant="contained" onClick={() => setScheduleOpen(true)}>
              Teslimat Planla
            </Button>
          )}
          {can('RECORD_DELIVERY') && (
            <Button variant="contained" onClick={() => setDeliverOpen(true)}>
              Teslimatı Kaydet
            </Button>
          )}
          {can('COMPLETE') && (
            <Button
              variant="contained"
              color="success"
              onClick={() => completeMutation.mutate()}
              disabled={completeMutation.isPending}
            >
              Teslim Aldım — Tamamla
            </Button>
          )}
          {can('CANCEL') && (
            <Button variant="outlined" color="error" onClick={() => setCancelOpen(true)}>
              İptal Et
            </Button>
          )}
        </Stack>
      )}

      <Grid container spacing={3} sx={{ mb: 3 }}>
        <Grid item xs={12} md={4}>
          <Card variant="outlined" sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                Taraflar
              </Typography>
              <Stack spacing={1}>
                <Typography variant="body2">
                  <strong>Satıcı:</strong> {agreement.sellerName} ({agreement.sellerCompanyName ?? '—'})
                </Typography>
                <Typography variant="body2">
                  <strong>Alıcı:</strong> {agreement.buyerName} ({agreement.buyerCompanyName ?? '—'})
                </Typography>
                <Typography variant="body2">
                  <strong>Teslim Yöntemi:</strong>{' '}
                  {agreement.deliveryMethod === 'SELLER_DELIVERS'
                    ? 'Satıcı teslim eder'
                    : 'Alıcı teslim alır'}
                </Typography>
                {agreement.deliveryAddress && (
                  <Typography variant="body2">
                    <strong>Adres:</strong> {agreement.deliveryAddress}
                  </Typography>
                )}
                {agreement.terms && (
                  <Typography variant="body2">
                    <strong>Şartlar:</strong> {agreement.terms}
                  </Typography>
                )}
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card variant="outlined" sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                Tutar & Komisyon
              </Typography>
              <Stack spacing={1}>
                <Typography variant="body2">
                  <strong>Miktar:</strong> <TonText value={agreement.quantityTon} />
                </Typography>
                <Typography variant="body2">
                  <strong>Birim Fiyat:</strong> <MoneyText value={agreement.unitPriceTry} /> / ton
                </Typography>
                <Typography variant="body2">
                  <strong>Toplam Tutar:</strong> <MoneyText value={agreement.totalAmountTry} />
                </Typography>
                {agreement.commissionAmountTry !== null && (
                  <Typography variant="body2">
                    <strong>Komisyon:</strong> <MoneyText value={agreement.commissionAmountTry} /> (
                    {agreement.commissionStrategy ?? '—'}
                    {agreement.commissionStatus ? ` · ${agreement.commissionStatus}` : ''})
                  </Typography>
                )}
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card variant="outlined" sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                Teslimat Bilgisi
              </Typography>
              {agreement.delivery ? (
                <Stack spacing={1}>
                  <Typography variant="body2">
                    <strong>Planlanan Tarih:</strong>{' '}
                    {agreement.delivery.scheduledDate
                      ? dayjs(agreement.delivery.scheduledDate).format('DD.MM.YYYY')
                      : '—'}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Nakliyeci:</strong> {agreement.delivery.carrierName ?? '—'}
                  </Typography>
                  <Typography variant="body2">
                    <strong>Plaka:</strong> {agreement.delivery.vehiclePlate ?? '—'}
                  </Typography>
                  {agreement.delivery.deliveredAt && (
                    <>
                      <Typography variant="body2">
                        <strong>Teslim Alan:</strong> {agreement.delivery.receiverName}
                      </Typography>
                      <Typography variant="body2">
                        <strong>Teslim Tarihi:</strong>{' '}
                        {dayjs(agreement.delivery.deliveredAt).format('DD.MM.YYYY HH:mm')}
                      </Typography>
                    </>
                  )}
                  {agreement.delivery.proofFileUrl && (
                    <Link
                      href={`${import.meta.env.VITE_API_URL.replace(/\/api$/, '')}${agreement.delivery.proofFileUrl}`}
                      target="_blank"
                      rel="noreferrer"
                    >
                      Teslimat kanıtını görüntüle
                    </Link>
                  )}
                </Stack>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  Henüz teslimat planlanmadı. Planlanan hedef:{' '}
                  {dayjs(agreement.plannedDeliveryDate).format('DD.MM.YYYY')}
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <StatusTimeline entityType="AGREEMENT" entityId={agreement.id} />

      <Dialog open={scheduleOpen} onClose={() => setScheduleOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Teslimat Planla</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <TextField
              label="Teslimat tarihi"
              type="date"
              InputLabelProps={{ shrink: true }}
              value={scheduledDate}
              onChange={(e) => setScheduledDate(e.target.value)}
              fullWidth
            />
            <TextField
              label="Nakliyeci firma"
              value={carrierName}
              onChange={(e) => setCarrierName(e.target.value)}
              fullWidth
            />
            <TextField
              label="Araç plakası (ör. 35 ABC 123)"
              value={vehiclePlate}
              onChange={(e) => setVehiclePlate(e.target.value)}
              fullWidth
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setScheduleOpen(false)}>Vazgeç</Button>
          <Button
            variant="contained"
            onClick={() => scheduleMutation.mutate()}
            disabled={scheduleMutation.isPending || !carrierName.trim() || !vehiclePlate.trim()}
          >
            Kaydet
          </Button>
        </DialogActions>
      </Dialog>

      <Dialog open={deliverOpen} onClose={() => setDeliverOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Teslimatı Kaydet</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <Typography variant="body2" color="text.secondary">
              Teslim edilecek miktar: <TonText value={agreement.quantityTon} />
            </Typography>
            <TextField
              label="Teslim alan kişi"
              value={receiverName}
              onChange={(e) => setReceiverName(e.target.value)}
              fullWidth
            />
            <Box>
              <FileUploadButton
                label={uploading ? 'Yükleniyor...' : 'İrsaliye / Kanıt Yükle'}
                accept="image/jpeg,image/png,application/pdf"
                disabled={uploading}
                onSelected={(file) => void handleFileSelected(file)}
              />
              {proofFileName && (
                <Typography variant="caption" display="block" color="success.main" sx={{ mt: 0.5 }}>
                  Yüklendi: {proofFileName}
                </Typography>
              )}
            </Box>
            <TextField
              label="Notlar (opsiyonel)"
              multiline
              rows={2}
              value={deliveryNotes}
              onChange={(e) => setDeliveryNotes(e.target.value)}
              fullWidth
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeliverOpen(false)}>Vazgeç</Button>
          <Button
            variant="contained"
            onClick={() => deliverMutation.mutate()}
            disabled={deliverMutation.isPending || !receiverName.trim() || !proofFileId}
          >
            Teslimatı Onayla
          </Button>
        </DialogActions>
      </Dialog>

      <Dialog open={cancelOpen} onClose={() => setCancelOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Anlaşmayı İptal Et</DialogTitle>
        <DialogContent>
          <TextField
            label="İptal gerekçesi"
            multiline
            rows={3}
            fullWidth
            sx={{ mt: 1 }}
            value={cancelReason}
            onChange={(e) => setCancelReason(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCancelOpen(false)}>Vazgeç</Button>
          <Button
            variant="contained"
            color="error"
            onClick={() => cancelMutation.mutate()}
            disabled={cancelMutation.isPending || !cancelReason.trim()}
          >
            İptali Onayla
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
