import { Alert, Box, Paper, Stack, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { errorMessage } from '../api/client';
import { fetchStatusHistory } from '../api/audit';
import { LoadingSpinner } from './LoadingSpinner';
import { StatusChip } from './StatusChip';

// shared/components/StatusTimeline.tsx  (Ferruh) — props değişmez (Ek E.2).
// Değiştirilemez durum geçmişini (/api/audit) dikey zaman çizelgesi olarak gösterir.
export function StatusTimeline(props: { entityType: 'LISTING' | 'RESERVATION' | 'AGREEMENT'; entityId: number }): JSX.Element {
  const { entityType, entityId } = props;
  const { data, isLoading, error } = useQuery({
    queryKey: ['audit', entityType, entityId],
    queryFn: () => fetchStatusHistory(entityType, entityId),
  });

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="subtitle1" fontWeight={600} gutterBottom>Durum geçmişi</Typography>
      {isLoading && <LoadingSpinner />}
      {error && <Alert severity="warning">{errorMessage(error, 'Durum geçmişi yüklenemedi.')}</Alert>}
      {data && data.length === 0 && <Typography color="text.secondary">Henüz kayıt yok.</Typography>}
      {data && data.length > 0 && (
        <Stack component="ol" spacing={0} sx={{ listStyle: 'none', p: 0, m: 0 }}>
          {data.map((entry, i) => (
            <Box component="li" key={entry.id} sx={{ display: 'flex', gap: 2 }}>
              <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                <Box sx={{ width: 12, height: 12, borderRadius: '50%', bgcolor: i === data.length - 1 ? 'primary.main' : 'grey.400', mt: 0.75 }} />
                {i < data.length - 1 && <Box sx={{ width: 2, flexGrow: 1, bgcolor: 'grey.300' }} />}
              </Box>
              <Box sx={{ pb: 2 }}>
                <StatusChip status={entry.toStatus} />
                <Typography variant="body2" sx={{ mt: 0.5 }}>
                  {entry.actorName} · {dayjs(entry.occurredAt).format('DD.MM.YYYY HH:mm')}
                </Typography>
                {entry.note && <Typography variant="body2" color="text.secondary">“{entry.note}”</Typography>}
              </Box>
            </Box>
          ))}
        </Stack>
      )}
    </Paper>
  );
}
