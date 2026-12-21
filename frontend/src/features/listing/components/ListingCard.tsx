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
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { MoneyText } from '../../../shared/components/MoneyText';
import { StatusChip } from '../../../shared/components/StatusChip';
import { TonText } from '../../../shared/components/TonText';
import type { ListingSummary } from '../../../shared/contracts';
import { CONDITION_LABEL } from '../types';

/**
 * Shared ListingCard matching Appendix E.2 signature verbatim.
 */
export function ListingCard(props: {
  listing: ListingSummary;
  onCompareToggle?: (id: number) => void;
  selected?: boolean;
}): JSX.Element {
  const { listing, onCompareToggle, selected = false } = props;
  const [imgFailed, setImgFailed] = useState(false);
  const showImg = Boolean(listing.coverPhotoUrl) && !imgFailed;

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
        {showImg ? (
          <CardMedia
            component="img"
            height="168"
            image={listing.coverPhotoUrl ?? ''}
            alt={listing.title}
            onError={() => setImgFailed(true)}
            sx={{ objectFit: 'cover', bgcolor: 'grey.200' }}
          />
        ) : (
          <Box
            aria-hidden
            sx={{
              height: 168, display: 'grid', placeItems: 'center', color: '#fff',
              background: 'repeating-linear-gradient(90deg, rgba(255,255,255,.07) 0 6px, transparent 6px 22px), linear-gradient(135deg, #0F172A, #334155)',
              fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 800, fontSize: 44, letterSpacing: '-0.03em',
            }}
          >
            Ø{listing.diameterMm}
          </Box>
        )}
        <CardContent>
          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
            <StatusChip
              status={listing.displayStatus}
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

          <Typography variant="subtitle1" fontWeight={700} noWrap title={listing.title}>
            {listing.title}
          </Typography>
          <Typography variant="body2" color="text.secondary" mb={1}>
            Ø{listing.diameterMm} · {listing.steelGrade} ·{' '}
            {CONDITION_LABEL[listing.materialCondition] ?? listing.materialCondition}
          </Typography>

          <Stack direction="row" justifyContent="space-between" alignItems="baseline" useFlexGap flexWrap="wrap" columnGap={1}>
            <Typography variant="h6" color="primary.main" fontWeight={800} sx={{ whiteSpace: 'nowrap' }}>
              <MoneyText value={listing.unitPriceTry} />
              <Typography component="span" variant="caption" color="text.secondary">
                {' '}
                / ton
              </Typography>
            </Typography>
            <Typography variant="body2" fontWeight={500} sx={{ whiteSpace: 'nowrap' }}>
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
