import { Box, Stack, Tooltip, Typography } from '@mui/material';
import type { StockSnapshot } from '../../../shared/contracts';

interface QuantityBarProps {
  stock: StockSnapshot;
}

export function QuantityBar({ stock }: QuantityBarProps): JSX.Element {
  const total = Math.max(stock.totalTon, 0.001);
  const availPct = Math.max(0, (stock.availableTon / total) * 100);
  const resPct = Math.max(0, (stock.reservedTon / total) * 100);
  const soldPct = Math.max(0, (stock.soldTon / total) * 100);

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" mb={0.75}>
        <Typography variant="body2" fontWeight={600}>
          Stok Dağılımı
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Toplam: {stock.totalTon.toFixed(3)} ton
        </Typography>
      </Stack>

      <Box
        sx={{
          display: 'flex',
          height: 12,
          borderRadius: 6,
          overflow: 'hidden',
          bgcolor: 'grey.200',
        }}
      >
        <Tooltip title={`Müsait: ${stock.availableTon.toFixed(3)} ton`}>
          <Box sx={{ width: `${availPct}%`, bgcolor: 'success.main' }} />
        </Tooltip>
        <Tooltip title={`Rezerve: ${stock.reservedTon.toFixed(3)} ton`}>
          <Box sx={{ width: `${resPct}%`, bgcolor: 'warning.main' }} />
        </Tooltip>
        <Tooltip title={`Satılan: ${stock.soldTon.toFixed(3)} ton`}>
          <Box sx={{ width: `${soldPct}%`, bgcolor: 'grey.500' }} />
        </Tooltip>
      </Box>

      <Stack direction="row" spacing={2} mt={1} flexWrap="wrap">
        <Typography variant="caption" color="success.dark">
          ● Müsait: {stock.availableTon.toFixed(3)} t
        </Typography>
        <Typography variant="caption" color="warning.dark">
          ● Rezerve: {stock.reservedTon.toFixed(3)} t
        </Typography>
        <Typography variant="caption" color="text.secondary">
          ● Satılan: {stock.soldTon.toFixed(3)} t
        </Typography>
      </Stack>
    </Box>
  );
}
