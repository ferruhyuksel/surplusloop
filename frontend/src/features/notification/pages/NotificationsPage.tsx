import DoneAllIcon from '@mui/icons-material/DoneAll';
import { Alert, Box, Button, Card, CardActionArea, CardContent, Chip, Pagination, Stack, ToggleButton, ToggleButtonGroup, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { fetchNotifications, markAllNotificationsRead, markNotificationRead } from '../api';
import type { AppNotification } from '../types';

const PAGE_SIZE = 20;

export function NotificationsPage(): JSX.Element {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [page, setPage] = useState(0);

  const query = useQuery({
    queryKey: ['notifications', 'page', unreadOnly, page],
    queryFn: () => fetchNotifications({ unreadOnly, page, size: PAGE_SIZE }),
  });
  const refresh = () => queryClient.invalidateQueries({ queryKey: ['notifications'] });

  const readMut = useMutation({ mutationFn: (id: number) => markNotificationRead(id), onSuccess: refresh });
  const readAllMut = useMutation({ mutationFn: markAllNotificationsRead, onSuccess: refresh });

  const open = (n: AppNotification) => {
    if (!n.read) readMut.mutate(n.id);
    if (n.link) navigate(n.link);
  };

  return (
    <Box>
      <PageHeader
        title="Bildirimler"
        actions={
          <Button startIcon={<DoneAllIcon />} disabled={readAllMut.isPending} onClick={() => readAllMut.mutate()}>
            Tümünü okundu işaretle
          </Button>
        }
      />
      <ToggleButtonGroup size="small" exclusive value={unreadOnly ? 'unread' : 'all'} sx={{ mb: 2 }}
        onChange={(_, v: string | null) => { if (v) { setUnreadOnly(v === 'unread'); setPage(0); } }}>
        <ToggleButton value="all">Tümü</ToggleButton>
        <ToggleButton value="unread">Okunmamış</ToggleButton>
      </ToggleButtonGroup>

      {query.isLoading && <LoadingSpinner />}
      {query.isError && <Alert severity="error">{errorMessage(query.error)}</Alert>}
      {query.data?.content.length === 0 && <EmptyState title="Bildirim yok" description="Yeni gelişmeler burada görünür." />}

      <Stack spacing={1}>
        {query.data?.content.map((n) => (
          <Card key={n.id} variant="outlined" sx={{ bgcolor: n.read ? 'background.paper' : 'action.hover' }}>
            <CardActionArea onClick={() => open(n)}>
              <CardContent>
                <Stack direction="row" justifyContent="space-between" alignItems="center" gap={1}>
                  <Typography fontWeight={n.read ? 500 : 700}>{n.title}</Typography>
                  <Stack direction="row" gap={1} alignItems="center">
                    {!n.read && <Chip size="small" color="primary" label="Yeni" />}
                    <Typography variant="caption" color="text.secondary">{dayjs(n.createdAt).format('DD.MM.YYYY HH:mm')}</Typography>
                  </Stack>
                </Stack>
                <Typography variant="body2" color="text.secondary">{n.message}</Typography>
              </CardContent>
            </CardActionArea>
          </Card>
        ))}
      </Stack>

      {query.data && query.data.totalPages > 1 && (
        <Stack alignItems="center" mt={3}>
          <Pagination count={query.data.totalPages} page={page + 1} onChange={(_, p) => setPage(p - 1)} />
        </Stack>
      )}
    </Box>
  );
}
