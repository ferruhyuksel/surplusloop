import { Typography } from '@mui/material';
import { MoneyText } from '../../../shared/components/MoneyText';

// features/commission/components/CommissionPreview.tsx (Furkan) — KİT PLACEHOLDER. Props değişmez (Ek E.2).
// Final: GET /api/commission/preview?amount= ile gerçek hesap.
const PLACEHOLDER_RATE = 0.03;

export function CommissionPreview(props: { amount: number }): JSX.Element {
  return (
    <Typography variant="body2" color="text.secondary">
      Tahmini komisyon (%3): <MoneyText value={Math.round(props.amount * PLACEHOLDER_RATE * 100) / 100} />
    </Typography>
  );
}
