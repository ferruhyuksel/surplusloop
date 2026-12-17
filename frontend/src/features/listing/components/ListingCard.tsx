import VerifiedIcon from '@mui/icons-material/Verified';
import {
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  CardMedia,
  Checkbox,
  Chip,
  Stack,
  Typography,
} from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import { MoneyText } from '../../../shared/components/MoneyText';
import { StatusChip } from '../../../shared/components/StatusChip';
import { TonText } from '../../../shared/components/TonText';
import type { ListingSummary } from '../../../shared/contracts';
import { CONDITION_LABEL, DISPLAY_STATUS_LABEL } from '../types';

/**
 * Shared ListingCard matching Appendix E.2 signature verbatim.
 */
export function ListingCard(props: {
  listing: ListingSummary;
  onCompareToggle?: (id: number) => void;
  selected?: boolean;
}): JSX.Element {
  const { listing, onCompareToggle, selected = false } = props;

  return (
    <Card
      variant="outlined"
      sx={{
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        borderColor: selected ? 'primary.main' : 'divider',
      }}
    >
      <CardActionArea component={RouterLink} to={`/listings/${listing.id}`}>
        <CardMedia
          component="img"
          height="168"
          image={listing.coverPhotoUrl ?? '/placeholder-rebar.jpg'}
          alt={listing.title}
          sx={{ objectFit: 'cover', bgcolor: 'grey.200' }}
        />
        <CardContent>
          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
            <StatusChip
              status={listing.displayStatus}
              label={DISPLAY_STATUS_LABEL[listing.displayStatus]}
            />
            {listing.hasMillCertificate && (
              <Chip
                size="small"
                color="success"
                variant="outlined"
                icon={<VerifiedIcon />}
                label="Sertifikalı"
              />
            )}
          </Stack>

          <Typography variant="subtitle1" fontWeight={600} noWrap>
            {listing.title}
          </Typography>
          <Typography variant="body2" color="text.secondary" mb={1}>
            Ø{listing.diameterMm} · {listing.steelGrade} ·{' '}
            {CONDITION_LABEL[listing.materialCondition] ?? listing.materialCondition}
          </Typography>

          <Stack direction="row" justifyContent="space-between" alignItems="baseline">
            <Typography variant="h6" color="primary.main" fontWeight={700}>
              <MoneyText amount={listing.unitPriceTry} />
              <Typography component="span" variant="caption" color="text.secondary">
                {' '}
                / ton
              </Typography>
            </Typography>
            <Typography variant="body2" fontWeight={500}>
              <TonText value={listing.availableTon} />
            </Typography>
          </Stack>

          <Typography variant="caption" color="text.secondary" display="block" mt={0.75}>
            {listing.city} / {listing.district} · {listing.sellerCompanyName}
          </Typography>
        </CardContent>
      </CardActionArea>

      {onCompareToggle && (
        <Box sx={{ px: 1.5, pb: 1, mt: 'auto', display: 'flex', justifyContent: 'flex-end' }}>
          <Button
            size="small"
            onClick={() => onCompareToggle(listing.id)}
            startIcon={<Checkbox size="small" checked={selected} sx={{ p: 0 }} />}
          >
            Karşılaştır
          </Button>
        </Box>
      )}
    </Card>
  );
}
