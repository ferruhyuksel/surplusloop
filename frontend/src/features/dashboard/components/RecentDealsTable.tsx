import { Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography } from '@mui/material';
import dayjs from 'dayjs';
import { EmptyState } from '../../../shared/components/EmptyState';
import { StatusChip } from '../../../shared/components/StatusChip';
import { formatMoney, formatTon } from '../../../shared/format';
import type { DealRow } from '../types';

export function RecentDealsTable({ deals, counterpartyLabel }: { deals: DealRow[]; counterpartyLabel: string }) {
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="h6" gutterBottom>Son işlemler</Typography>
      {deals.length === 0 ? (
        <EmptyState title="Henüz işlem yok" description="Anlaşma yapıldığında burada görünecek." />
      ) : (
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Tarih</TableCell><TableCell>İlan</TableCell><TableCell>{counterpartyLabel}</TableCell>
                <TableCell align="right">Miktar</TableCell><TableCell align="right">Tutar</TableCell><TableCell>Durum</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {deals.map((d) => (
                <TableRow key={d.agreementId} hover>
                  <TableCell>{dayjs(d.createdAt).format('DD.MM.YYYY')}</TableCell>
                  <TableCell>{d.listingTitle}</TableCell>
                  <TableCell>{d.counterpartyName}</TableCell>
                  <TableCell align="right">{formatTon(d.quantityTon)}</TableCell>
                  <TableCell align="right">{formatMoney(d.totalAmountTry)}</TableCell>
                  <TableCell><StatusChip status={d.status} /></TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Paper>
  );
}
