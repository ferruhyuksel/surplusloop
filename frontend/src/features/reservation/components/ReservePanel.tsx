import { Button, Paper, Typography } from '@mui/material';
import type { ListingDetail } from '../../../shared/contracts';
import { TonText } from '../../../shared/components/TonText';

// features/reservation/components/ReservePanel.tsx  (Emircan) — KİT PLACEHOLDER. Props değişmez (Ek E.2).
export function ReservePanel(props: { listing: ListingDetail; onReserved?: () => void }): JSX.Element {
  const { listing } = props;
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="subtitle1" fontWeight={600}>Rezervasyon</Typography>
      <Typography variant="body2">Müsait: <TonText value={listing.stock.availableTon} /></Typography>
      <Typography variant="body2" sx={{ mb: 1 }}>Min. sipariş: <TonText value={listing.minOrderTon} /></Typography>
      <Button variant="contained" fullWidth disabled>Rezerve et (yakında)</Button>
    </Paper>
  );
}
