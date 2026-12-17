import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Box, Button, Link, Paper, Stack, TextField, Typography } from '@mui/material';
import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Link as RouterLink, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { login } from '../api';
import { loginSchema, type LoginForm } from '../schemas';

export function LoginPage() {
  const { isAuthenticated, loginWithToken } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from ?? '/';

  const { register, handleSubmit, formState: { errors } } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: '', password: '' },
  });

  const mutation = useMutation({
    mutationFn: login,
    onSuccess: (res) => {
      loginWithToken(res.token, res.user);
      navigate(from, { replace: true });
    },
  });

  if (isAuthenticated && !mutation.isSuccess) return <Navigate to="/" replace />;

  return (
    <Box sx={{ maxWidth: 420, mx: 'auto' }}>
      <Paper variant="outlined" sx={{ p: 4 }}>
        <Typography variant="h5" component="h1" fontWeight={600} gutterBottom>Giriş yap</Typography>
        <Box component="form" noValidate onSubmit={handleSubmit((v) => mutation.mutate(v))}>
          <Stack spacing={2}>
            {mutation.isError && <Alert severity="error">{errorMessage(mutation.error, 'Giriş yapılamadı.')}</Alert>}
            <TextField label="E-posta" type="email" autoComplete="email" autoFocus {...register('email')}
              error={!!errors.email} helperText={errors.email?.message} />
            <TextField label="Şifre" type="password" autoComplete="current-password" {...register('password')}
              error={!!errors.password} helperText={errors.password?.message} />
            <Button type="submit" variant="contained" size="large" disabled={mutation.isPending}>
              {mutation.isPending ? 'Giriş yapılıyor…' : 'Giriş yap'}
            </Button>
            <Typography variant="body2" textAlign="center">
              Hesabınız yok mu? <Link component={RouterLink} to="/register">Kayıt olun</Link>
            </Typography>
          </Stack>
        </Box>
      </Paper>
    </Box>
  );
}
