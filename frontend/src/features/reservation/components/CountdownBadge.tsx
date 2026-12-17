import AccessTimeIcon from '@mui/icons-material/AccessTime';
import { Chip } from '@mui/material';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';

function formatRemaining(expiresAt: string, nowMs: number): { label: string; expired: boolean; urgent: boolean } {
  const diffSec = Math.floor((dayjs(expiresAt).valueOf() - nowMs) / 1000);
  if (diffSec <= 0) {
    return { label: 'Süre doldu', expired: true, urgent: true };
  }
  const days = Math.floor(diffSec / 86400);
  const hours = Math.floor((diffSec % 86400) / 3600);
  const mins = Math.floor((diffSec % 3600) / 60);
  const secs = diffSec % 60;

  let label: string;
  if (days > 0) {
    label = `${days} g ${hours} sa kaldı`;
  } else if (hours > 0) {
    label = `${hours} sa ${mins} dk kaldı`;
  } else {
    label = `${mins} dk ${secs} sn kaldı`;
  }

  return { label, expired: false, urgent: diffSec < 2 * 3600 };
}

/**
 * Aktif rezervasyon için canlı geri sayım rozeti (Bölüm 12.4-C).
 */
export function CountdownBadge({ expiresAt }: { expiresAt: string | null }): JSX.Element | null {
  const [nowMs, setNowMs] = useState<number>(() => Date.now());

  useEffect(() => {
    if (!expiresAt) return undefined;
    const diffSec = Math.floor((dayjs(expiresAt).valueOf() - Date.now()) / 1000);
    const intervalMs = diffSec < 3600 ? 1000 : 30000;
    const timer = window.setInterval(() => setNowMs(Date.now()), intervalMs);
    return () => window.clearInterval(timer);
  }, [expiresAt]);

  if (!expiresAt) return null;

  const { label, expired, urgent } = formatRemaining(expiresAt, nowMs);
  const color = expired ? 'error' : urgent ? 'warning' : 'info';

  return (
    <Chip
      icon={<AccessTimeIcon />}
      label={label}
      color={color}
      variant="outlined"
      size="small"
      title={`Bitiş: ${dayjs(expiresAt).format('DD.MM.YYYY HH:mm')}`}
    />
  );
}
