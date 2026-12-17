import { zodResolver } from '@hookform/resolvers/zod';
import {
  Alert,
  Box,
  Button,
  Checkbox,
  FormControlLabel,
  Grid,
  MenuItem,
  Paper,
  Stack,
  Step,
  StepLabel,
  Stepper,
  TextField,
} from '@mui/material';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { useNavigate, useParams } from 'react-router-dom';
import { z } from 'zod';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import {
  createListing,
  fetchListingDetail,
  fetchListingMeta,
  publishListing,
  updateListing,
  uploadListingDocument,
} from '../api';
import { PhotoUploader } from '../components/PhotoUploader';
import type { ListingFormValues } from '../types';

const STEPS = ['Spesifikasyon', 'Miktar & Fiyat', 'Konum & Sahiplik', 'Fotoğraflar'];

const schema = z.object({
  title: z.string().min(3, 'Başlık en az 3 karakter olmalı').max(120),
  description: z.string().max(2000).default(''),
  diameterMm: z.coerce.number().int().refine(
    (v) => [8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32].includes(v),
    'Geçerli bir çap seçin',
  ),
  steelGrade: z.string().min(1),
  lengthType: z.string().min(1),
  avgLengthM: z.coerce.number().min(0.5).max(12).nullable().optional(),
  materialCondition: z.string().min(1),
  hasMillCertificate: z.boolean(),
  totalQuantityTon: z.coerce.number().positive('Pozitif olmalı').max(1000),
  minOrderTon: z.coerce.number().positive('Pozitif olmalı'),
  unitPriceTry: z.coerce.number().positive('Pozitif olmalı'),
  city: z.string().min(1, 'İl zorunlu').max(50),
  district: z.string().min(1, 'İlçe zorunlu').max(50),
  addressLine: z.string().max(250).default(''),
  ownershipDeclared: z.boolean(),
});

export function ListingFormPage(): JSX.Element {
  const { id } = useParams<{ id: string }>();
  const listingId = id ? Number(id) : undefined;
  const isEdit = Boolean(listingId);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [step, setStep] = useState(0);
  const [createdId, setCreatedId] = useState<number | undefined>(listingId);
  const [photos, setPhotos] = useState<{ id: number; url: string }[]>([]);
  const [docType, setDocType] = useState('MILL_CERTIFICATE');
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const metaQuery = useQuery({ queryKey: ['listing-meta'], queryFn: fetchListingMeta });
  const detailQuery = useQuery({
    queryKey: ['listing', listingId],
    queryFn: () => fetchListingDetail(listingId!),
    enabled: Boolean(listingId),
  });

  const isPublished = detailQuery.data?.displayStatus === 'AVAILABLE' || detailQuery.data?.displayStatus === 'RESERVED';
  const isClosed = isEdit && detailQuery.data?.displayStatus === 'SOLD';

  const { control, handleSubmit, reset, watch, formState: { errors } } = useForm<ListingFormValues>({
    resolver: zodResolver(schema) as never,
    defaultValues: {
      title: '',
      description: '',
      diameterMm: 16,
      steelGrade: 'B500C',
      lengthType: 'STANDARD_12M',
      avgLengthM: null,
      materialCondition: 'SURPLUS_CLEAN',
      hasMillCertificate: true,
      totalQuantityTon: 10,
      minOrderTon: 2,
      unitPriceTry: 21500,
      city: '',
      district: '',
      addressLine: '',
      ownershipDeclared: false,
    },
  });

  useEffect(() => {
    if (detailQuery.data) {
      const d = detailQuery.data;
      reset({
        title: d.title,
        description: d.description ?? '',
        diameterMm: d.diameterMm,
        steelGrade: d.steelGrade,
        lengthType: d.lengthType,
        avgLengthM: d.avgLengthM,
        materialCondition: d.materialCondition,
        hasMillCertificate: d.hasMillCertificate,
        totalQuantityTon: d.stock.totalTon,
        minOrderTon: d.minOrderTon,
        unitPriceTry: d.unitPriceTry,
        city: d.city,
        district: d.district,
        addressLine: d.addressLine ?? '',
        ownershipDeclared: true,
      });
      setPhotos(d.photos);
      setCreatedId(d.id);
    }
  }, [detailQuery.data, reset]);

  const totalTon = watch('totalQuantityTon') || 0;
  const unitPrice = watch('unitPriceTry') || 0;
  const lengthType = watch('lengthType');

  const saveDraft = async (values: ListingFormValues, shouldPublish: boolean) => {
    setSubmitError(null);
    setSaving(true);
    try {
      const target = createdId
        ? await updateListing(createdId, values)
        : await createListing(values);
      setCreatedId(target.id);
      if (shouldPublish) {
        await publishListing(target.id);
      }
      await queryClient.invalidateQueries({ queryKey: ['my-listings'] });
      await queryClient.invalidateQueries({ queryKey: ['listing', target.id] });
      if (shouldPublish || isEdit) {
        navigate(`/listings/${target.id}`);
      } else {
        setStep(3);
      }
    } catch {
      setSubmitError('İşlem tamamlanamadı. Girilen değerleri ve ön şartları (fotoğraf, sahiplik beyanı) kontrol edin.');
    } finally {
      setSaving(false);
    }
  };

  const handleDocUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !createdId) return;
    try {
      await uploadListingDocument(createdId, file, docType);
    } catch {
      setSubmitError('Belge yüklenemedi (PDF, maks. 5 MB).');
    } finally {
      e.target.value = '';
    }
  };

  if (metaQuery.isLoading || (isEdit && detailQuery.isLoading)) {
    return <LoadingSpinner />;
  }

  const meta = metaQuery.data;
  if (!meta) {
    return <Alert severity="error">Seçenek listeleri yüklenemedi.</Alert>;
  }

  return (
    <Box>
      <PageHeader
        title={isEdit ? 'İlanı Düzenle' : 'Yeni İlan Oluştur'}
        subtitle={
          isPublished
            ? 'Yayınlı ilanda yalnızca açıklama, fiyat, minimum sipariş ve toplam miktar güncellenebilir.'
            : '4 adımda yapılandırılmış inşaat demiri ilanınızı oluşturun.'
        }
      />

      <Stepper activeStep={step} sx={{ mb: 4 }}>
        {STEPS.map((label) => (
          <Step key={label}>
            <StepLabel>{label}</StepLabel>
          </Step>
        ))}
      </Stepper>

      {submitError && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {submitError}
        </Alert>
      )}

      <Paper variant="outlined" sx={{ p: 3 }}>
        {step === 0 && (
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <Controller
                name="title"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    label="İlan Başlığı"
                    fullWidth
                    disabled={isPublished}
                    error={Boolean(errors.title)}
                    helperText={errors.title?.message}
                  />
                )}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller
                name="diameterMm"
                control={control}
                render={({ field }) => (
                  <TextField {...field} select label="Çap (mm)" fullWidth disabled={isPublished}>
                    {meta.diametersMm.map((d) => (
                      <MenuItem key={d} value={d}>
                        Ø{d} mm
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller
                name="steelGrade"
                control={control}
                render={({ field }) => (
                  <TextField {...field} select label="Çelik Sınıfı" fullWidth disabled={isPublished}>
                    {meta.steelGrades.map((opt) => (
                      <MenuItem key={opt.value} value={opt.value}>
                        {opt.label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller
                name="materialCondition"
                control={control}
                render={({ field }) => (
                  <TextField {...field} select label="Malzeme Durumu" fullWidth disabled={isPublished}>
                    {meta.materialConditions.map((opt) => (
                      <MenuItem key={opt.value} value={opt.value}>
                        {opt.label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <Controller
                name="lengthType"
                control={control}
                render={({ field }) => (
                  <TextField {...field} select label="Boy Tipi" fullWidth disabled={isPublished}>
                    {meta.lengthTypes.map((opt) => (
                      <MenuItem key={opt.value} value={opt.value}>
                        {opt.label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            {lengthType === 'CUT_PIECES' && (
              <Grid item xs={12} sm={6}>
                <Controller
                  name="avgLengthM"
                  control={control}
                  render={({ field }) => (
                    <TextField
                      {...field}
                      value={field.value ?? ''}
                      type="number"
                      label="Ortalama Boy (m)"
                      fullWidth
                      disabled={isPublished}
                      inputProps={{ step: '0.1', min: '0.5', max: '12' }}
                    />
                  )}
                />
              </Grid>
            )}
            <Grid item xs={12}>
              <Controller
                name="description"
                control={control}
                render={({ field }) => (
                  <TextField {...field} label="Açıklama" fullWidth multiline rows={3} />
                )}
              />
            </Grid>
            <Grid item xs={12}>
              <Controller
                name="hasMillCertificate"
                control={control}
                render={({ field }) => (
                  <FormControlLabel
                    control={<Checkbox checked={field.value} onChange={field.onChange} disabled={isPublished} />}
                    label="Fabrika test sertifikası mevcut"
                  />
                )}
              />
            </Grid>
          </Grid>
        )}

        {step === 1 && (
          <Grid container spacing={2}>
            <Grid item xs={12} sm={4}>
              <Controller
                name="totalQuantityTon"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    type="number"
                    label="Toplam Miktar (ton)"
                    fullWidth
                    inputProps={{ step: '0.001' }}
                    error={Boolean(errors.totalQuantityTon)}
                    helperText={errors.totalQuantityTon?.message}
                  />
                )}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller
                name="minOrderTon"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    type="number"
                    label="Minimum Sipariş (ton)"
                    fullWidth
                    inputProps={{ step: '0.001' }}
                    error={Boolean(errors.minOrderTon)}
                    helperText={errors.minOrderTon?.message}
                  />
                )}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller
                name="unitPriceTry"
                control={control}
                render={({ field }) => (
                  <TextField
                    {...field}
                    type="number"
                    label="Birim Fiyat (TL / ton)"
                    fullWidth
                    inputProps={{ step: '0.01' }}
                    error={Boolean(errors.unitPriceTry)}
                    helperText={errors.unitPriceTry?.message}
                  />
                )}
              />
            </Grid>
            <Grid item xs={12}>
              <Alert severity="info">
                Tahmini toplam değer: <strong><MoneyText value={totalTon * unitPrice} /></strong>
              </Alert>
            </Grid>
          </Grid>
        )}

        {step === 2 && (
          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <Controller
                name="city"
                control={control}
                render={({ field }) => (
                  <TextField {...field} label="İl" fullWidth disabled={isPublished} error={Boolean(errors.city)} helperText={errors.city?.message} />
                )}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <Controller
                name="district"
                control={control}
                render={({ field }) => (
                  <TextField {...field} label="İlçe" fullWidth disabled={isPublished} error={Boolean(errors.district)} helperText={errors.district?.message} />
                )}
              />
            </Grid>
            <Grid item xs={12}>
              <Controller
                name="addressLine"
                control={control}
                render={({ field }) => (
                  <TextField {...field} label="Adres / Saha Tarifi" fullWidth disabled={isPublished} />
                )}
              />
            </Grid>
            <Grid item xs={12}>
              <Controller
                name="ownershipDeclared"
                control={control}
                render={({ field }) => (
                  <FormControlLabel
                    control={<Checkbox checked={field.value} onChange={field.onChange} disabled={isPublished} />}
                    label="Bu malzemenin şirketimize ait olduğunu ve satış yetkimizin bulunduğunu beyan ederim."
                  />
                )}
              />
            </Grid>
            {createdId && (
              <Grid item xs={12}>
                <Stack direction="row" spacing={2} alignItems="center">
                  <TextField
                    select
                    size="small"
                    label="Belge Türü"
                    value={docType}
                    onChange={(e) => setDocType(e.target.value)}
                    sx={{ minWidth: 240 }}
                  >
                    {meta.docTypes.map((opt) => (
                      <MenuItem key={opt.value} value={opt.value}>
                        {opt.label}
                      </MenuItem>
                    ))}
                  </TextField>
                  <Button component="label" variant="outlined" disabled={isClosed}>
                    PDF Belge Yükle
                    <input type="file" accept="application/pdf" hidden onChange={handleDocUpload} />
                  </Button>
                </Stack>
              </Grid>
            )}
          </Grid>
        )}

        {step === 3 && (
          <PhotoUploader listingId={createdId} photos={photos} onChange={setPhotos} disabled={isClosed} />
        )}

        <Stack direction="row" justifyContent="space-between" mt={4}>
          <Button disabled={step === 0} onClick={() => setStep((s) => s - 1)}>
            Geri
          </Button>
          <Stack direction="row" spacing={1.5}>
            {step < STEPS.length - 1 ? (
              <Button variant="contained" onClick={() => setStep((s) => s + 1)}>
                İleri
              </Button>
            ) : (
              <>
                <Button
                  variant="outlined"
                  disabled={saving}
                  onClick={handleSubmit((vals) => saveDraft(vals, false))}
                >
                  Taslak Kaydet
                </Button>
                <Button
                  variant="contained"
                  disabled={saving}
                  onClick={handleSubmit((vals) => saveDraft(vals, true))}
                >
                  Yayınla
                </Button>
              </>
            )}
          </Stack>
        </Stack>
      </Paper>
    </Box>
  );
}
