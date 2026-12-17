import { Box, CircularProgress } from '@mui/material';

export function LoadingSpinner({ label = 'Yükleniyor…' }: { label?: string }) {
  return (
    <Box role="status" aria-label={label} sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
      <CircularProgress />
    </Box>
  );
}
