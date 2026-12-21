import { createTheme } from '@mui/material/styles';
import { trTR } from '@mui/material/locale';

// Tasarım dili: koyu "çelik" mürekkep + güvenlik turuncusu. Turuncu yalnızca eylem/vurgu içindir.
const INK = '#0F172A';
const ORANGE = '#C2410C'; // beyaz üzerinde 5.2:1 kontrast
const HEADING = '"Plus Jakarta Sans", "Inter", system-ui, sans-serif';

export const theme = createTheme(
  {
    palette: {
      primary: { main: ORANGE, dark: '#9A3412', light: '#FB923C', contrastText: '#FFFFFF' },
      secondary: { main: INK },
      background: { default: '#F8FAFC', paper: '#FFFFFF' },
      text: { primary: INK, secondary: '#475569' },
      divider: '#E2E8F0',
      success: { main: '#15803D' },
    },
    shape: { borderRadius: 12 },
    typography: {
      fontFamily: '"Inter", system-ui, -apple-system, "Segoe UI", sans-serif',
      h1: { fontFamily: HEADING, fontWeight: 800, letterSpacing: '-0.03em' },
      h2: { fontFamily: HEADING, fontWeight: 800, letterSpacing: '-0.02em' },
      h3: { fontFamily: HEADING, fontWeight: 800, letterSpacing: '-0.02em' },
      h4: { fontFamily: HEADING, fontWeight: 700, letterSpacing: '-0.01em' },
      h5: { fontFamily: HEADING, fontWeight: 700 },
      h6: { fontFamily: HEADING, fontWeight: 700 },
      button: { textTransform: 'none', fontWeight: 600 },
    },
    components: {
      MuiButton: {
        defaultProps: { disableElevation: true },
        styleOverrides: { root: { borderRadius: 10, minHeight: 40 } },
      },
      MuiCard: {
        styleOverrides: {
          root: {
            transition: 'box-shadow .2s ease, transform .2s ease, border-color .2s ease',
            '&:hover': { boxShadow: '0 12px 28px rgba(15,23,42,.10)', borderColor: '#CBD5E1' },
            '@media (prefers-reduced-motion: reduce)': { transition: 'none' },
          },
        },
      },
      MuiPaper: { styleOverrides: { outlined: { borderColor: '#E2E8F0' } } },
      MuiChip: { styleOverrides: { root: { fontWeight: 600 } } },
      MuiOutlinedInput: { styleOverrides: { root: { borderRadius: 10, backgroundColor: '#fff' } } },
    },
  },
  trTR,
);
