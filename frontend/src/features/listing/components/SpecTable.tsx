import { Paper, Table, TableBody, TableCell, TableRow, Typography } from '@mui/material';
import type { ListingDetail } from '../../../shared/contracts';
import { CONDITION_LABEL, LENGTH_TYPE_LABEL } from '../types';

interface SpecTableProps {
  listing: ListingDetail;
}

export function SpecTable({ listing }: SpecTableProps): JSX.Element {
  const rows: { label: string; value: string }[] = [
    { label: 'Çap', value: `Ø${listing.diameterMm} mm` },
    { label: 'Çelik Sınıfı', value: listing.steelGrade },
    {
      label: 'Boy Tipi',
      value:
        listing.lengthType === 'CUT_PIECES' && listing.avgLengthM
          ? `${LENGTH_TYPE_LABEL[listing.lengthType]} (Ort. ${listing.avgLengthM} m)`
          : LENGTH_TYPE_LABEL[listing.lengthType] ?? listing.lengthType,
    },
    { label: 'Durum', value: CONDITION_LABEL[listing.materialCondition] ?? listing.materialCondition },
    { label: 'Fabrika Sertifikası', value: listing.hasMillCertificate ? 'Var' : 'Yok' },
    { label: 'Min. Sipariş', value: `${listing.minOrderTon.toFixed(3)} ton` },
    { label: 'Konum', value: `${listing.city} / ${listing.district}` },
  ];

  return (
    <Paper variant="outlined" sx={{ overflow: 'hidden' }}>
      <Typography variant="subtitle1" fontWeight={600} sx={{ px: 2, py: 1.5, bgcolor: 'grey.50' }}>
        Teknik Özellikler
      </Typography>
      <Table size="small">
        <TableBody>
          {rows.map((row) => (
            <TableRow key={row.label}>
              <TableCell sx={{ fontWeight: 500, color: 'text.secondary', width: '40%' }}>
                {row.label}
              </TableCell>
              <TableCell>{row.value}</TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </Paper>
  );
}
