import { Card, CardActionArea, CardActions, CardContent, Checkbox, FormControlLabel, Stack, Typography } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import type { ListingSummary } from '../../../shared/contracts';
import { MoneyText } from '../../../shared/components/MoneyText';
import { StatusChip } from '../../../shared/components/StatusChip';
import { TonText } from '../../../shared/components/TonText';

// features/listing/components/ListingCard.tsx  (Seyyidziya) — KİT PLACEHOLDER. Props değişmez (Ek E.2).
export function ListingCard(props: { listing: ListingSummary; onCompareToggle?: (id: number) => void; selected?: boolean }): JSX.Element {
  const { listing, onCompareToggle, selected } = props;
  return (
    <Card variant="outlined">
      <CardActionArea component={RouterLink} to={`/listings/${listing.id}`}>
        <CardContent>
          <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1 }}>
            <Typography variant="subtitle2" color="text.secondary">
              Ø{listing.diameterMm} · {listing.steelGrade}
            </Typography>
            <StatusChip status={listing.displayStatus} />
          </Stack>
          <Typography variant="subtitle1" fontWeight={600} gutterBottom>{listing.title}</Typography>
          <Typography variant="body2" color="text.secondary">{listing.city} / {listing.district}</Typography>
          <Typography variant="body2">Müsait: <TonText value={listing.availableTon} /></Typography>
          <Typography variant="body2" fontWeight={600}><MoneyText value={listing.unitPriceTry} /> / ton</Typography>
        </CardContent>
      </CardActionArea>
      {onCompareToggle && (
        <CardActions>
          <FormControlLabel
            control={<Checkbox checked={selected ?? false} onChange={() => onCompareToggle(listing.id)} />}
            label="Karşılaştır"
          />
        </CardActions>
      )}
    </Card>
  );
}
