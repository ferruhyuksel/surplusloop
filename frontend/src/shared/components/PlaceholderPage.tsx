import { Alert, Paper, Typography } from '@mui/material';
import { PageHeader } from './PageHeader';

/** Kit: sahibi gerçek sayfayı yazana kadar route'u dolduran geçici sayfa. */
export function PlaceholderPage({ title, owner, description }: { title: string; owner: string; description?: string }) {
  return (
    <>
      <PageHeader title={title} />
      <Paper variant="outlined" sx={{ p: 3 }}>
        <Alert severity="info" sx={{ mb: 2 }}>
          Bu sayfa henüz yapılmadı — sahibi: <strong>{owner}</strong>
        </Alert>
        {description && <Typography color="text.secondary">{description}</Typography>}
      </Paper>
    </>
  );
}
