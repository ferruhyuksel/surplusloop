import { Box, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { MoneyText } from '../../../shared/components/MoneyText';
import { fetchCommissionPreview } from '../api';
import type { CommissionPayer, CommissionStrategyType } from '../types';

const STRATEGY_LABELS: Record<CommissionStrategyType, string> = {
  PERCENTAGE: 'Yüzde',
  TIERED: 'Dilimli',
  FIXED_PLUS_PERCENTAGE: 'Sabit + Yüzde',
};

const PAYER_LABELS: Record<CommissionPayer, string> = {
  SELLER: 'Satıcı öder',
  BUYER: 'Alıcı öder',
  SPLIT: 'Ortak paylaşım',
};

export function CommissionPreview({ amount }: { amount: number }) {
  const validAmount = Number.isFinite(amount) && amount > 0;
  const { data, isLoading, isError } = useQuery({
    queryKey: ['commission-preview', amount],
    queryFn: () => fetchCommissionPreview(amount),
    enabled: validAmount,
  });

  if (!validAmount) {
    return (
      <Typography variant="body2" color="text.secondary">
        Tahmini komisyon: —
      </Typography>
    );
  }

  if (isLoading) {
    return (
      <Typography variant="body2" color="text.secondary">
        Komisyon hesaplanıyor...
      </Typography>
    );
  }

  if (isError || !data) {
    return (
      <Typography variant="body2" color="error">
        Komisyon önizlemesi alınamadı.
      </Typography>
    );
  }

  return (
    <Box sx={{ mt: 1 }}>
      <Typography variant="body2" fontWeight={600}>
        Tahmini platform komisyonu: <MoneyText value={data.amountTry} />
      </Typography>
      <Typography variant="caption" color="text.secondary">
        Model: {STRATEGY_LABELS[data.strategyType] ?? data.strategyType} ·{' '}
        {PAYER_LABELS[data.payer] ?? data.payer}
      </Typography>
    </Box>
  );
}
