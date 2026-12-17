import { zodResolver } from '@hookform/resolvers/zod';
import {
  Alert, Box, Button, Checkbox, Divider, FormControlLabel, FormGroup, FormHelperText, Grid, Link, Paper, TextField, Typography,
} from '@mui/material';
import { useMutation } from '@tanstack/react-query';
import { Controller, useForm } from 'react-hook-form';
import { Link as RouterLink, Navigate, useNavigate } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { applyServerFieldErrors } from '../../../shared/forms';
import { register as registerUser } from '../api';
import { CompanyTypeSelect } from '../components/CompanyTypeSelect';
import { registerSchema, type RegisterForm } from '../schemas';
import type { RegisterPayload } from '../types';

export function RegisterPage() {
  const { isAuthenticated, loginWithToken } = useAuth();
  const navigate = useNavigate();

  const { register, control, handleSubmit, setError, formState: { errors } } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      fullName: '', email: '', password: '', passwordConfirm: '', isBuyer: true, isSeller: false,
      company: { name: '', taxNumber: '', city: '', phone: '', companyType: 'CONTRACTOR' },
    },
  });

  const mutation = useMutation({
    mutationFn: (v: RegisterForm) => {
      const roles: RegisterPayload['roles'] = [];
      if (v.isBuyer) roles.push('BUYER');
      if (v.isSeller) roles.push('SELLER');
      return registerUser({ email: v.email, password: v.password, fullName: v.fullName, roles, company: v.company });
    },
    onSuccess: (res) => {
      loginWithToken(res.token, res.user);
      navigate('/dashboard', { replace: true });
    },
    onError: (err) => applyServerFieldErrors(err, setError),
  });

  if (isAuthenticated && !mutation.isSuccess) return <Navigate to="/" replace />;

  return (
    <Box sx={{ maxWidth: 720, mx: 'auto' }}>
      <Paper variant="outlined" sx={{ p: 4 }}>
        <Typography variant="h5" component="h1" fontWeight={600} gutterBottom>Kayıt ol</Typography>
        <Box component="form" noValidate onSubmit={handleSubmit((v) => mutation.mutate(v))}>
          {mutation.isError && <Alert severity="error" sx={{ mb: 2 }}>{errorMessage(mutation.error, 'Kayıt yapılamadı.')}</Alert>}

          <Typography variant="subtitle1" fontWeight={600} sx={{ mb: 1 }}>Hesap bilgileri</Typography>
          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <TextField fullWidth label="Ad soyad" autoComplete="name" {...register('fullName')}
                error={!!errors.fullName} helperText={errors.fullName?.message} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField fullWidth label="E-posta" type="email" autoComplete="email" {...register('email')}
                error={!!errors.email} helperText={errors.email?.message} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField fullWidth label="Şifre" type="password" autoComplete="new-password" {...register('password')}
                error={!!errors.password} helperText={errors.password?.message ?? 'En az 8 karakter, harf ve rakam'} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField fullWidth label="Şifre (tekrar)" type="password" autoComplete="new-password" {...register('passwordConfirm')}
                error={!!errors.passwordConfirm} helperText={errors.passwordConfirm?.message} />
            </Grid>
            <Grid item xs={12}>
              <FormGroup row>
                <Controller name="isBuyer" control={control} render={({ field }) => (
                  <FormControlLabel control={<Checkbox checked={field.value} onChange={(e) => field.onChange(e.target.checked)} />}
                    label="Alıcıyım (malzeme arıyorum)" />
                )} />
                <Controller name="isSeller" control={control} render={({ field }) => (
                  <FormControlLabel control={<Checkbox checked={field.value} onChange={(e) => field.onChange(e.target.checked)} />}
                    label="Satıcıyım (fazla malzemem var)" />
                )} />
              </FormGroup>
              {errors.isSeller && <FormHelperText error>{errors.isSeller.message}</FormHelperText>}
            </Grid>
          </Grid>

          <Divider sx={{ my: 3 }} />
          <Typography variant="subtitle1" fontWeight={600} sx={{ mb: 1 }}>Şirket bilgileri</Typography>
          <Grid container spacing={2}>
            <Grid item xs={12} sm={8}>
              <TextField fullWidth label="Şirket adı" {...register('company.name')}
                error={!!errors.company?.name} helperText={errors.company?.name?.message} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Controller name="company.companyType" control={control} render={({ field }) => (
                <CompanyTypeSelect fullWidth {...field} />
              )} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Vergi no" inputProps={{ inputMode: 'numeric', maxLength: 10 }} {...register('company.taxNumber')}
                error={!!errors.company?.taxNumber} helperText={errors.company?.taxNumber?.message} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Şehir" {...register('company.city')}
                error={!!errors.company?.city} helperText={errors.company?.city?.message} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Telefon" type="tel" {...register('company.phone')}
                error={!!errors.company?.phone} helperText={errors.company?.phone?.message} />
            </Grid>
          </Grid>

          <Button type="submit" variant="contained" size="large" fullWidth sx={{ mt: 3 }} disabled={mutation.isPending}>
            {mutation.isPending ? 'Kaydediliyor…' : 'Kayıt ol'}
          </Button>
          <Typography variant="body2" textAlign="center" sx={{ mt: 2 }}>
            Zaten hesabınız var mı? <Link component={RouterLink} to="/login">Giriş yapın</Link>
          </Typography>
        </Box>
      </Paper>
    </Box>
  );
}
