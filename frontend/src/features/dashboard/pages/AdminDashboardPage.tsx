import DownloadIcon from '@mui/icons-material/Download';
import { Alert, Button, Paper, Stack, TextField, Typography } from '@mui/material';
import Grid from '@mui/material/Grid';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Bar, BarChart, CartesianGrid, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { errorMessage } from '../../../shared/api/client';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { STATUS_LABELS } from '../../../shared/components/statusLabels';
import { formatMoney } from '../../../shared/format';
import { downloadTransactionsCsv, getAdminDashboard } from '../api';
import { KpiCard } from '../components/KpiCard';

const COLORS = ['#1565c0', '#2e7d32', '#ed6c02', '#6a1b9a', '#c62828', '#00838f'];

function ChartCard({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <Paper variant="outlined" sx={{ p: 2, height: 340 }}>
      <Typography variant="subtitle1" fontWeight={600} gutterBottom>{title}</Typography>
      <ResponsiveContainer width="100%" height="88%">{children as React.ReactElement}</ResponsiveContainer>
    </Paper>
  );
}

export function AdminDashboardPage() {
  const { data, isLoading, error } = useQuery({ queryKey: ['dashboard', 'admin'], queryFn: getAdminDashboard });
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const csv = useMutation({ mutationFn: () => downloadTransactionsCsv(from, to) });

  if (isLoading) return <LoadingSpinner />;
  if (error || !data) return <Alert severity="error">{errorMessage(error)}</Alert>;

  const statusData = Object.entries(data.listingsByStatus).map(([status, count]) => ({
    name: STATUS_LABELS[status]?.label ?? status, count,
  }));

  return (
    <>
      <PageHeader
        title="Platform panosu"
        subtitle="Kullanıcı, ilan, işlem hacmi ve komisyon özeti"
        actions={
          <Stack direction="row" spacing={1} alignItems="center">
            <TextField size="small" type="date" label="Başlangıç" value={from} onChange={(e) => setFrom(e.target.value)} InputLabelProps={{ shrink: true }} />
            <TextField size="small" type="date" label="Bitiş" value={to} onChange={(e) => setTo(e.target.value)} InputLabelProps={{ shrink: true }} />
            <Button variant="contained" startIcon={<DownloadIcon />} disabled={csv.isPending} onClick={() => csv.mutate()}>
              CSV indir
            </Button>
          </Stack>
        }
      />
      {csv.isError && <Alert severity="error" sx={{ mb: 2 }}>{errorMessage(csv.error)}</Alert>}

      <Grid container spacing={2} sx={{ mb: 2 }}>
        <Grid item xs={6} md={3}><KpiCard label="Kullanıcı / şirket" value={`${data.userCount} / ${data.companyCount}`} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Toplam işlem hacmi (GMV)" value={formatMoney(data.gmvTry)} /></Grid>
        <Grid item xs={6} md={3}>
          <KpiCard label="Komisyon geliri" value={formatMoney(data.commissionFinalTry)} hint={`Tahmini: ${formatMoney(data.commissionEstimatedTry)}`} />
        </Grid>
        <Grid item xs={6} md={3}>
          <KpiCard label="Yayından ilk rezervasyona" value={data.avgHoursToFirstReservation == null ? '—' : `${data.avgHoursToFirstReservation.toFixed(1)} saat`} hint="ortalama süre" />
        </Grid>
      </Grid>

      <Grid container spacing={2}>
        <Grid item xs={12} md={7}>
          <ChartCard title="Aylık işlem adedi (son 12 ay)">
            <LineChart data={data.monthly}>
              <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="month" /><YAxis allowDecimals={false} />
              <Tooltip /><Line type="monotone" dataKey="dealCount" name="İşlem" stroke={COLORS[0]} strokeWidth={2} />
            </LineChart>
          </ChartCard>
        </Grid>
        <Grid item xs={12} md={5}>
          <ChartCard title="İlanlar (durum)">
            <BarChart data={statusData}>
              <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" interval={0} fontSize={11} /><YAxis allowDecimals={false} />
              <Tooltip /><Bar dataKey="count" name="İlan" fill={COLORS[1]} />
            </BarChart>
          </ChartCard>
        </Grid>
        <Grid item xs={12} md={6}>
          <ChartCard title="Şehir dağılımı (ilan)">
            <PieChart>
              <Pie data={data.cityDistribution} dataKey="listingCount" nameKey="city" outerRadius={90} label>
                {data.cityDistribution.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
              </Pie>
              <Tooltip /><Legend />
            </PieChart>
          </ChartCard>
        </Grid>
        <Grid item xs={12} md={6}>
          <ChartCard title="En çok rezerve edilen çaplar (ton)">
            <BarChart data={data.diameterDemand.map((d) => ({ ...d, name: `Ø${d.diameterMm}` }))}>
              <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" /><YAxis />
              <Tooltip /><Bar dataKey="reservedTon" name="Rezerve (ton)" fill={COLORS[2]} />
            </BarChart>
          </ChartCard>
        </Grid>
      </Grid>
    </>
  );
}
