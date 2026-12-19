import CloseIcon from '@mui/icons-material/Close';
import { Box, Button, Drawer, IconButton, Stack, Table, TableBody, TableCell, TableRow, Typography } from '@mui/material';
import type { ReactNode } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { MoneyText } from '../../../shared/components/MoneyText';
import { TonText } from '../../../shared/components/TonText';
import type { ListingSummary } from '../../../shared/contracts';
import { CONDITION_OPTIONS, labelOf } from '../types';

/** En fazla 3 ilanı yan yana karşılaştırır (Bölüm 12.3-D). */
export function CompareDrawer(props: {
  open: boolean;
  listings: ListingSummary[];
  onClose: () => void;
  onRemove: (id: number) => void;
}): JSX.Element {
  const { open, listings, onClose, onRemove } = props;

  const rows: { label: string; render: (l: ListingSummary) => ReactNode }[] = [
    { label: 'Çap', render: (l) => `Ø${l.diameterMm} mm` },
    { label: 'Sınıf', render: (l) => l.steelGrade },
    { label: 'Durum', render: (l) => labelOf(CONDITION_OPTIONS, l.materialCondition) },
    { label: 'Müsait miktar', render: (l) => <TonText value={l.availableTon} /> },
    { label: 'Birim fiyat', render: (l) => <MoneyText value={l.unitPriceTry} /> },
    { label: 'Şehir', render: (l) => `${l.city} / ${l.district}` },
    { label: 'Sertifika', render: (l) => (l.hasMillCertificate ? 'Var' : 'Yok') },
    { label: 'Satıcı', render: (l) => l.sellerCompanyName },
  ];

  return (
    <Drawer anchor="bottom" open={open} onClose={onClose}>
      <Box sx={{ p: 2, maxHeight: '70vh', overflow: 'auto' }}>
        <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="h6">İlan karşılaştırma ({listings.length}/3)</Typography>
          <IconButton onClick={onClose} aria-label="Kapat"><CloseIcon /></IconButton>
        </Stack>
        {listings.length < 2 ? (
          <Typography color="text.secondary">Karşılaştırmak için en az 2 ilan seçin.</Typography>
        ) : (
          <Table size="small">
            <TableBody>
              <TableRow>
                <TableCell />
                {listings.map((l) => (
                  <TableCell key={l.id}>
                    <Typography fontWeight={600} component={RouterLink} to={`/listings/${l.id}`} sx={{ textDecoration: 'none', color: 'primary.main' }}>
                      {l.title}
                    </Typography>
                    <Box><Button size="small" onClick={() => onRemove(l.id)}>Çıkar</Button></Box>
                  </TableCell>
                ))}
              </TableRow>
              {rows.map((r) => (
                <TableRow key={r.label}>
                  <TableCell component="th" scope="row" sx={{ fontWeight: 600 }}>{r.label}</TableCell>
                  {listings.map((l) => <TableCell key={l.id}>{r.render(l)}</TableCell>)}
                </TableRow>
              ))}
            </TableBody>
          </Table>
        )}
      </Box>
    </Drawer>
  );
}
