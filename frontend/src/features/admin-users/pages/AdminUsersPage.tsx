import SearchIcon from '@mui/icons-material/Search';
import {
  Alert, Button, InputAdornment, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow, TextField,
} from '@mui/material';
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { ConfirmDialog } from '../../../shared/components/ConfirmDialog';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { changeUserStatus, searchUsers } from '../api';
import type { AdminUser } from '../types';

const SEARCH_DEBOUNCE_MS = 300;

export function AdminUsersPage() {
  const { user: me } = useAuth();
  const queryClient = useQueryClient();
  const [input, setInput] = useState('');
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [target, setTarget] = useState<AdminUser | null>(null);

  useEffect(() => {
    const t = setTimeout(() => { setQ(input.trim()); setPage(0); }, SEARCH_DEBOUNCE_MS);
    return () => clearTimeout(t);
  }, [input]);

  const { data, isLoading, error } = useQuery({
    queryKey: ['admin-users', q, page, size],
    queryFn: () => searchUsers({ q, page, size }),
    placeholderData: keepPreviousData,
  });

  const mutation = useMutation({
    mutationFn: (u: AdminUser) => changeUserStatus(u.id, u.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE'),
    onSuccess: () => {
      setTarget(null);
      void queryClient.invalidateQueries({ queryKey: ['admin-users'] });
    },
  });

  const suspending = target?.status === 'ACTIVE';

  return (
    <>
      <PageHeader title="Kullanıcı yönetimi" subtitle="Kullanıcıları arayın, askıya alın veya yeniden etkinleştirin." />
      <TextField
        fullWidth placeholder="E-posta, ad veya şirket ara" value={input} onChange={(e) => setInput(e.target.value)} sx={{ mb: 2 }}
        InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon /></InputAdornment> }}
      />
      {mutation.isError && <Alert severity="error" sx={{ mb: 2 }}>{errorMessage(mutation.error)}</Alert>}
      {isLoading && <LoadingSpinner />}
      {error && <Alert severity="error">{errorMessage(error, 'Kullanıcılar yüklenemedi.')}</Alert>}
      {data && data.content.length === 0 && <EmptyState title="Kullanıcı bulunamadı" description="Arama kriterini değiştirin." />}
      {data && data.content.length > 0 && (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>#</TableCell>
                  <TableCell>Ad soyad</TableCell>
                  <TableCell>E-posta</TableCell>
                  <TableCell>Şirket</TableCell>
                  <TableCell>Roller</TableCell>
                  <TableCell>Kayıt</TableCell>
                  <TableCell>Durum</TableCell>
                  <TableCell align="right">İşlem</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.content.map((u) => (
                  <TableRow key={u.id} hover>
                    <TableCell>{u.id}</TableCell>
                    <TableCell>{u.fullName}</TableCell>
                    <TableCell>{u.email}</TableCell>
                    <TableCell>{u.companyName ?? '—'}</TableCell>
                    <TableCell>{u.roles.join(', ')}</TableCell>
                    <TableCell>{dayjs(u.createdAt).format('DD.MM.YYYY')}</TableCell>
                    <TableCell><StatusChip status={u.status} /></TableCell>
                    <TableCell align="right">
                      <Button size="small" color={u.status === 'ACTIVE' ? 'error' : 'success'}
                        disabled={u.id === me?.id} onClick={() => setTarget(u)}>
                        {u.status === 'ACTIVE' ? 'Askıya al' : 'Etkinleştir'}
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
          <TablePagination
            component="div" count={data.totalElements} page={page} rowsPerPage={size}
            rowsPerPageOptions={[10, 20, 50]}
            onPageChange={(_, p: number) => setPage(p)}
            onRowsPerPageChange={(e) => { setSize(Number(e.target.value)); setPage(0); }}
          />
        </Paper>
      )}
      <ConfirmDialog
        open={target !== null}
        title={suspending ? 'Kullanıcı askıya alınsın mı?' : 'Kullanıcı etkinleştirilsin mi?'}
        message={target && (suspending
          ? `${target.fullName} (${target.email}) giriş yapamayacak ve oturumu hemen kapanacak.`
          : `${target.fullName} (${target.email}) yeniden giriş yapabilecek.`)}
        confirmText={suspending ? 'Askıya al' : 'Etkinleştir'}
        destructive={suspending}
        loading={mutation.isPending}
        onConfirm={() => target && mutation.mutate(target)}
        onClose={() => setTarget(null)}
      />
    </>
  );
}
