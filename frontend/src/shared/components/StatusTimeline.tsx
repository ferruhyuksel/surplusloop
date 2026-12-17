import { Paper, Typography } from '@mui/material';

// shared/components/StatusTimeline.tsx  (Ferruh) — KİT PLACEHOLDER.
// Sprint 2'de GET /api/audit/{entityType}/{entityId} ile dikey zaman çizelgesi olacak. Props değişmez (Ek E.2).
export function StatusTimeline(props: { entityType: 'LISTING' | 'RESERVATION' | 'AGREEMENT'; entityId: number }): JSX.Element {
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="subtitle2">Durum geçmişi</Typography>
      <Typography variant="body2" color="text.secondary">
        {props.entityType} #{props.entityId} için zaman çizelgesi yakında.
      </Typography>
    </Paper>
  );
}
