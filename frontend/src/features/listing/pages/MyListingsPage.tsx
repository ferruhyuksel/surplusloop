import AddIcon from '@mui/icons-material/Add';
import {
  Alert,
  Box,
  Button,
  Paper,
  Stack,
  Tab,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Tabs,
  Typography,
} from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { EmptyState } from '../../../shared/components/EmptyState';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { TonText } from '../../../shared/components/TonText';
import type { ListingDisplayStatus } from '../../../shared/contracts';
import { fetchMyListings } from '../api';
import { DISPLAY_STATUS_LABEL } from '../types';

const TABS: { label: string; value: ListingDisplayStatus | 'ALL' }[] = [
  { label: 'Tümü', value: 'ALL' },
  { label: 'Müsait', value: 'AVAILABLE' },
  { label: 'Rezerve', value: 'RESERVED' },
  { label: 'Taslak', value: 'DRAFT' },
  { label: 'Yayından Kalktı', value: 'WITHDRAWN' },
  { label: 'Satıldı', value: 'SOLD' },
];

export function MyListingsPage(): JSX.Element {
  const [tab, setTab] = useState<ListingDisplayStatus | 'ALL'>('ALL');

  const query = useQuery({
    queryKey: ['my-listings', tab],
    queryFn: () => fetchMyListings(tab === 'ALL' ? undefined : tab),
  });

  return (
    <Box>
      <PageHeader
        title="İlanlarım"
        subtitle="Oluşturduğunuz tüm taslak, yayınlı ve geçmiş ilanları buradan yönetebilirsiniz."
        action={
          <Button component={RouterLink} to="/listings/new" variant="contained" startIcon={<AddIcon />}>
            Yeni İlan
          </Button>
        }
      />

      <Tabs
        value={tab}
        onChange={(_, val: ListingDisplayStatus | 'ALL') => setTab(val)}
        sx={{ mb: 2 }}
        variant="scrollable"
        scrollButtons="auto"
      >
        {TABS.map((t) => (
          <Tab key={t.value} value={t.value} label={t.label} />
        ))}
      </Tabs>

      {query.isLoading && <LoadingSpinner />}
      {query.isError && <Alert severity="error">İlanlarınız yüklenirken hata oluştu.</Alert>}
      {query.data && query.data.length === 0 && (
        <EmptyState
          title="Bu sekmede ilan bulunmuyor"
          description="Yeni bir inşaat demiri ilanı oluşturarak başlayabilirsiniz."
        />
      )}

      {query.data && query.data.length > 0 && (
        <Paper variant="outlined" sx={{ overflowX: 'auto' }}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>İlan</TableCell>
                <TableCell>Özellik</TableCell>
                <TableCell>Durum</TableCell>
                <TableCell align="right">Müsait / Toplam</TableCell>
                <TableCell align="right">Birim Fiyat</TableCell>
                <TableCell align="right">İşlem</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {query.data.map((item) => (
                <TableRow key={item.id} hover>
                  <TableCell>
                    <Typography variant="body2" fontWeight={600}>
                      {item.title}
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      {item.city} / {item.district}
                    </Typography>
                  </TableCell>
                  <TableCell>
                    Ø{item.diameterMm} · {item.steelGrade}
                  </TableCell>
                  <TableCell>
                    <StatusChip
                      status={item.displayStatus}
                      label={DISPLAY_STATUS_LABEL[item.displayStatus]}
                    />
                  </TableCell>
                  <TableCell align="right">
                    <TonText value={item.availableTon} /> / <TonText value={item.stock.totalTon} />
                  </TableCell>
                  <TableCell align="right">
                    <MoneyText amount={item.unitPriceTry} />
                  </TableCell>
                  <TableCell align="right">
                    <Stack direction="row" spacing={1} justifyContent="flex-end">
                      <Button size="small" component={RouterLink} to={`/listings/${item.id}`}>
                        Detay
                      </Button>
                      {item.allowedActions.includes('EDIT') && (
                        <Button size="small" component={RouterLink} to={`/listings/${item.id}/edit`}>
                          Düzenle
                        </Button>
                      )}
                    </Stack>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </Paper>
      )}
    </Box>
  );
}
