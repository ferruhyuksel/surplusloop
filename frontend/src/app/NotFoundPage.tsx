import { Button } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import { EmptyState } from '../shared/components/EmptyState';

export function NotFoundPage() {
  return (
    <EmptyState
      title="Sayfa bulunamadı"
      description="Aradığınız sayfa yok veya taşınmış olabilir."
      action={<Button component={RouterLink} to="/" variant="contained">Ana sayfa</Button>}
    />
  );
}
