import {
  Alert,
  Box,
  Button,
  FormControl,
  InputLabel,
  MenuItem,
  Paper,
  Select,
  Tab,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Tabs,
} from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { errorMessage } from '../../../shared/api/client';
import { LoadingSpinner } from '../../../shared/components/LoadingSpinner';
import { MoneyText } from '../../../shared/components/MoneyText';
import { PageHeader } from '../../../shared/components/PageHeader';
import { StatusChip } from '../../../shared/components/StatusChip';
import { TonText } from '../../../shared/components/TonText';
import { fetchMyAgreements } from '../api';
import type { AgreementStatus } from '../types';

export function MyTransactionsPage() {
  const [roleTab, setRoleTab] = useState<'ALL' | 'SELLER' | 'BUYER'>('ALL');
  const [statusFilter, setStatusFilter] = useState<AgreementStatus | 'ALL'>('ALL');

  const query = useQuery({
    queryKey: ['my-agreements', roleTab, statusFilter],
    queryFn: () =>
      fetchMyAgreements(
        roleTab === 'ALL' ? undefined : roleTab,
        statusFilter === 'ALL' ? undefined : statusFilter,
      ),
  });

  return (
    <Box>
      <PageHeader
        title="İşlemlerim"
        subtitle="Satış ve alış anlaşmalarınızı buradan takip edebilirsiniz."
      />

      <Box
        sx={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: 2,
          mb: 2,
        }}
      >
        <Tabs value={roleTab} onChange={(_, val: 'ALL' | 'SELLER' | 'BUYER') => setRoleTab(val)}>
          <Tab label="Tümü" value="ALL" />
          <Tab label="Satışlarım" value="SELLER" />
          <Tab label="Alımlarım" value="BUYER" />
        </Tabs>

        <FormControl size="small" sx={{ minWidth: 180 }}>
          <InputLabel>Durum</InputLabel>
          <Select
            value={statusFilter}
            label="Durum"
            onChange={(e) => setStatusFilter(e.target.value as AgreementStatus | 'ALL')}
          >
            <MenuItem value="ALL">Tümü</MenuItem>
            <MenuItem value="PROPOSED">Önerildi</MenuItem>
            <MenuItem value="AGREED">Anlaşıldı</MenuItem>
            <MenuItem value="DELIVERY_SCHEDULED">Teslimat Planlandı</MenuItem>
            <MenuItem value="DELIVERED">Teslim Edildi</MenuItem>
            <MenuItem value="COMPLETED">Tamamlandı</MenuItem>
            <MenuItem value="CANCELLED">İptal</MenuItem>
          </Select>
        </FormControl>
      </Box>

      {query.isLoading && <LoadingSpinner />}
      {query.isError && (
        <Alert severity="error">
          {errorMessage(query.error, 'İşlemler yüklenemedi.')}
        </Alert>
      )}

      {query.data && (
        <TableContainer component={Paper} variant="outlined">
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>#</TableCell>
                <TableCell>İlan</TableCell>
                <TableCell>Miktar</TableCell>
                <TableCell>Toplam</TableCell>
                <TableCell>Komisyon</TableCell>
                <TableCell>Durum</TableCell>
                <TableCell>Tarih</TableCell>
                <TableCell align="right">İşlem</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {query.data.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={8} align="center">
                    Henüz işlem kaydınız bulunmuyor.
                  </TableCell>
                </TableRow>
              ) : (
                query.data.map((agreement) => (
                  <TableRow key={agreement.id}>
                    <TableCell>#{agreement.id}</TableCell>
                    <TableCell>{agreement.listingTitle}</TableCell>
                    <TableCell>
                      <TonText value={agreement.quantityTon} />
                    </TableCell>
                    <TableCell>
                      <MoneyText value={agreement.totalAmountTry} />
                    </TableCell>
                    <TableCell>
                      {agreement.commissionAmountTry !== null ? (
                        <MoneyText value={agreement.commissionAmountTry} />
                      ) : (
                        '—'
                      )}
                    </TableCell>
                    <TableCell>
                      <StatusChip status={agreement.status} />
                    </TableCell>
                    <TableCell>{dayjs(agreement.createdAt).format('DD.MM.YYYY')}</TableCell>
                    <TableCell align="right">
                      <Button
                        size="small"
                        variant="outlined"
                        component={RouterLink}
                        to={`/agreements/${agreement.id}`}
                      >
                        Detay
                      </Button>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  );
}
