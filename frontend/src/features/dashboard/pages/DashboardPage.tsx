import { Alert, Box, Button, Stack, Tab, Tabs } from '@mui/material';
import Grid from '@mui/material/Grid';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { useAuth } from '../../../shared/auth/authContextValue';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { PageHeader } from '../../../shared/components/PageHeader';
import { formatMoney, formatTon } from '../../../shared/format';
import { getBuyerDashboard, getSellerDashboard } from '../api';
import { KpiCard } from '../components/KpiCard';
import { RecentDealsTable } from '../components/RecentDealsTable';

function SellerPanel() {
  const { data, isLoading, error } = useQuery({ queryKey: ['dashboard', 'seller'], queryFn: getSellerDashboard });
  if (isLoading) return <LoadingSpinner />;
  if (error || !data) return <Alert severity="error">{errorMessage(error)}</Alert>;
  return (
    <Stack spacing={3}>
      <Grid container spacing={2}>
        <Grid item xs={6} md={3}><KpiCard label="Aktif ilan" value={data.activeListings} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Toplam stok" value={formatTon(data.totalTon)} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Rezerve" value={formatTon(data.reservedTon)} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Satılan" value={formatTon(data.soldTon)} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Bekleyen rezervasyon" value={data.pendingReservations} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Tamamlanan işlem" value={data.completedDeals} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Ciro" value={formatMoney(data.completedRevenueTry)} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Ödenen komisyon" value={formatMoney(data.paidCommissionTry)} /></Grid>
      </Grid>
      <Stack direction="row" spacing={1} flexWrap="wrap">
        <Button variant="contained" component={RouterLink} to="/listings/new">Yeni ilan</Button>
        <Button component={RouterLink} to="/my/listings">İlanlarım</Button>
        <Button component={RouterLink} to="/my/incoming-reservations">Gelen rezervasyonlar</Button>
      </Stack>
      <RecentDealsTable deals={data.recentDeals} counterpartyLabel="Alıcı" />
    </Stack>
  );
}

function BuyerPanel() {
  const { data, isLoading, error } = useQuery({ queryKey: ['dashboard', 'buyer'], queryFn: getBuyerDashboard });
  if (isLoading) return <LoadingSpinner />;
  if (error || !data) return <Alert severity="error">{errorMessage(error)}</Alert>;
  return (
    <Stack spacing={3}>
      <Grid container spacing={2}>
        <Grid item xs={6} md={3}><KpiCard label="Aktif rezervasyon" value={data.activeReservations} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Devam eden işlem" value={data.ongoingDeals} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Tamamlanan alım" value={data.completedPurchases} hint={`${formatTon(data.completedTon)} · ${formatMoney(data.completedSpendTry)}`} /></Grid>
        <Grid item xs={6} md={3}><KpiCard label="Kayıtlı arama" value={data.savedSearches} hint={`${data.unreadNotifications} okunmamış bildirim`} /></Grid>
      </Grid>
      <Stack direction="row" spacing={1} flexWrap="wrap">
        <Button variant="contained" component={RouterLink} to="/search">İlan ara</Button>
        <Button component={RouterLink} to="/my/reservations">Rezervasyonlarım</Button>
        <Button component={RouterLink} to="/my/saved-searches">Kayıtlı aramalar</Button>
      </Stack>
      <RecentDealsTable deals={data.recentDeals} counterpartyLabel="Satıcı" />
    </Stack>
  );
}

/** Role göre pano; hem SELLER hem BUYER ise iki sekme (Bölüm 12.2-C). */
export function DashboardPage() {
  const { hasRole } = useAuth();
  const isSeller = hasRole('SELLER');
  const isBuyer = hasRole('BUYER');
  const [tab, setTab] = useState<'seller' | 'buyer'>(isSeller ? 'seller' : 'buyer');

  if (!isSeller && !isBuyer) {
    return (
      <>
        <PageHeader title="Panom" />
        <Alert severity="info">Bu rol için pano yok. Yönetici iseniz <RouterLink to="/admin/dashboard">Platform panosuna</RouterLink> gidin.</Alert>
      </>
    );
  }
  return (
    <>
      <PageHeader title="Panom" subtitle="Özet göstergeler ve son işlemler" />
      {isSeller && isBuyer && (
        <Tabs value={tab} onChange={(_, v: 'seller' | 'buyer') => setTab(v)} sx={{ mb: 2 }}>
          <Tab value="seller" label="Satıcı" />
          <Tab value="buyer" label="Alıcı" />
        </Tabs>
      )}
      <Box>{tab === 'seller' && isSeller ? <SellerPanel /> : <BuyerPanel />}</Box>
    </>
  );
}
