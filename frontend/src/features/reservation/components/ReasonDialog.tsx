import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogContentText,
  DialogTitle,
  TextField,
} from '@mui/material';
import { useEffect, useState } from 'react';

interface ReasonDialogProps {
  open: boolean;
  title: string;
  description: string;
  label?: string;
  confirmText?: string;
  required?: boolean;
  loading?: boolean;
  onConfirm: (reason: string) => void;
  onClose: () => void;
}

/**
 * Ret ve iptal işlemleri için gerekçe giriş penceresi.
 */
export function ReasonDialog({
  open,
  title,
  description,
  label = 'Gerekçe',
  confirmText = 'Onayla',
  required = true,
  loading = false,
  onConfirm,
  onClose,
}: ReasonDialogProps): JSX.Element {
  const [reason, setReason] = useState('');
  const [touched, setTouched] = useState(false);

  useEffect(() => {
    if (open) {
      setReason('');
      setTouched(false);
    }
  }, [open]);

  const trimmed = reason.trim();
  const hasError = required && touched && trimmed.length === 0;

  const handleSubmit = () => {
    setTouched(true);
    if (required && trimmed.length === 0) return;
    onConfirm(trimmed);
  };

  return (
    <Dialog open={open} onClose={loading ? undefined : onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{title}</DialogTitle>
      <DialogContent>
        <DialogContentText sx={{ mb: 2 }}>{description}</DialogContentText>
        <TextField
          autoFocus
          fullWidth
          multiline
          minRows={3}
          label={label}
          value={reason}
          onChange={(e) => setReason(e.target.value)}
          onBlur={() => setTouched(true)}
          error={hasError}
          helperText={hasError ? 'Lütfen bir gerekçe giriniz.' : `${reason.length}/500`}
          inputProps={{ maxLength: 500 }}
          disabled={loading}
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={loading}>
          Vazgeç
        </Button>
        <Button
          onClick={handleSubmit}
          disabled={loading || (required && trimmed.length === 0)}
          variant="contained"
          color="error"
        >
          {confirmText}
        </Button>
      </DialogActions>
    </Dialog>
  );
}
