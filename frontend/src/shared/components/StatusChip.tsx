import { Chip } from '@mui/material';
import { STATUS_LABELS } from './statusLabels';

export function StatusChip({ status, size = 'small' }: { status: string; size?: 'small' | 'medium' }) {
  const meta = STATUS_LABELS[status] ?? { label: status, color: 'default' as const };
  return <Chip label={meta.label} color={meta.color} size={size} />;
}
