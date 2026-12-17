import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Box, Button, Paper, Stack, Tab, Tabs, TextField, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { applyServerFieldErrors } from '../../../shared/forms';
import { changePassword, getMe, updateMe } from '../api';
import { CompanyTypeSelect } from '../components/CompanyTypeSelect';
import {
  companySchema, passwordChangeSchema, profileSchema, type CompanyForm, type PasswordChangeForm, type ProfileForm,
} from '../schemas';
import type { UserProfile } from '../types';

const ME_KEY = ['users', 'me'];

export function ProfilePage() {
  const [tab, setTab] = useState(0);
  const { data: me, isLoading, error } = useQuery({ queryKey: ME_KEY, queryFn: getMe });

  return (
    <>
      <PageHeader title="Profil" subtitle={me?.email} actions={me && <StatusChip status={me.status} size="medium" />} />
      {isLoading && <LoadingSpinner />}
      {error && <Alert severity="error">{errorMessage(error, 'Profil yüklenemedi.')}</Alert>}
      {me && (
        <Paper variant="outlined">
          <Tabs value={tab} onChange={(_, v: number) => setTab(v)} sx={{ borderBottom: 1, borderColor: 'divider', px: 2 }}>
            <Tab label="Profil" />
            <Tab label="Şirket" disabled={!me.company} />
            <Tab label="Şifre" />
          </Tabs>
          <Box sx={{ p: 3, maxWidth: 560 }}>
            {tab === 0 && <ProfileTab me={me} />}
            {tab === 1 && me.company && <CompanyTab me={me} />}
            {tab === 2 && <PasswordTab />}
          </Box>
        </Paper>
      )}
    </>
  );
}

function useSaveProfile() {
  const queryClient = useQueryClient();
  const { updateCurrentUser } = useAuth();
  return useMutation({
    mutationFn: updateMe,
    onSuccess: (updated) => {
      queryClient.setQueryData(ME_KEY, updated);
      updateCurrentUser({ id: updated.id, fullName: updated.fullName, email: updated.email, companyName: updated.companyName, roles: updated.roles });
    },
  });
}

function companyPayload(me: UserProfile) {
  return me.company
    ? { name: me.company.name, city: me.company.city, phone: me.company.phone, companyType: me.company.companyType }
    : undefined;
}

function ProfileTab({ me }: { me: UserProfile }) {
  const save = useSaveProfile();
  const { register, handleSubmit, setError, formState: { errors, isDirty } } = useForm<ProfileForm>({
    resolver: zodResolver(profileSchema),
    defaultValues: { fullName: me.fullName },
  });
  return (
    <Box component="form" noValidate
      onSubmit={handleSubmit((v) => save.mutate({ fullName: v.fullName, company: companyPayload(me) }, {
        onError: (e) => applyServerFieldErrors(e, setError),
      }))}>
      <Stack spacing={2}>
        {save.isSuccess && <Alert severity="success">Profil güncellendi.</Alert>}
        {save.isError && <Alert severity="error">{errorMessage(save.error)}</Alert>}
        <TextField label="Ad soyad" {...register('fullName')} error={!!errors.fullName} helperText={errors.fullName?.message} />
        <TextField label="E-posta" value={me.email} disabled helperText="E-posta değiştirilemez" />
        <Typography variant="body2" color="text.secondary">Roller: {me.roles.join(', ')}</Typography>
        <Box><Button type="submit" variant="contained" disabled={!isDirty || save.isPending}>Kaydet</Button></Box>
      </Stack>
    </Box>
  );
}

function CompanyTab({ me }: { me: UserProfile }) {
  const save = useSaveProfile();
  const company = me.company!;
  const { register, control, handleSubmit, reset, setError, formState: { errors, isDirty } } = useForm<CompanyForm>({
    resolver: zodResolver(companySchema),
    defaultValues: { name: company.name, city: company.city, phone: company.phone, companyType: company.companyType },
  });
  useEffect(() => reset({ name: company.name, city: company.city, phone: company.phone, companyType: company.companyType }), [company, reset]);

  return (
    <Box component="form" noValidate
      onSubmit={handleSubmit((v) => save.mutate({ fullName: me.fullName, company: v }, {
        onError: (e) => applyServerFieldErrors(e, setError),
      }))}>
      <Stack spacing={2}>
        {save.isSuccess && <Alert severity="success">Şirket bilgileri güncellendi.</Alert>}
        {save.isError && <Alert severity="error">{errorMessage(save.error)}</Alert>}
        <TextField label="Şirket adı" {...register('name')} error={!!errors.name} helperText={errors.name?.message} />
        <TextField label="Vergi no" value={company.taxNumber} disabled helperText="Vergi numarası değiştirilemez" />
        <Controller name="companyType" control={control} render={({ field }) => <CompanyTypeSelect {...field} />} />
        <TextField label="Şehir" {...register('city')} error={!!errors.city} helperText={errors.city?.message} />
        <TextField label="Telefon" type="tel" {...register('phone')} error={!!errors.phone} helperText={errors.phone?.message} />
        <Box><Button type="submit" variant="contained" disabled={!isDirty || save.isPending}>Kaydet</Button></Box>
      </Stack>
    </Box>
  );
}

function PasswordTab() {
  const { register, handleSubmit, reset, setError, formState: { errors } } = useForm<PasswordChangeForm>({
    resolver: zodResolver(passwordChangeSchema),
    defaultValues: { currentPassword: '', newPassword: '', newPasswordConfirm: '' },
  });
  const mutation = useMutation({
    mutationFn: (v: PasswordChangeForm) => changePassword({ currentPassword: v.currentPassword, newPassword: v.newPassword }),
    onSuccess: () => reset(),
    onError: (e) => applyServerFieldErrors(e, setError),
  });
  return (
    <Box component="form" noValidate onSubmit={handleSubmit((v) => mutation.mutate(v))}>
      <Stack spacing={2}>
        {mutation.isSuccess && <Alert severity="success">Şifreniz değiştirildi.</Alert>}
        {mutation.isError && <Alert severity="error">{errorMessage(mutation.error)}</Alert>}
        <TextField label="Mevcut şifre" type="password" autoComplete="current-password" {...register('currentPassword')}
          error={!!errors.currentPassword} helperText={errors.currentPassword?.message} />
        <TextField label="Yeni şifre" type="password" autoComplete="new-password" {...register('newPassword')}
          error={!!errors.newPassword} helperText={errors.newPassword?.message ?? 'En az 8 karakter, harf ve rakam'} />
        <TextField label="Yeni şifre (tekrar)" type="password" autoComplete="new-password" {...register('newPasswordConfirm')}
          error={!!errors.newPasswordConfirm} helperText={errors.newPasswordConfirm?.message} />
        <Box><Button type="submit" variant="contained" disabled={mutation.isPending}>Şifreyi değiştir</Button></Box>
      </Stack>
    </Box>
  );
}
