import { createTheme } from '@mui/material/styles';
import { trTR } from '@mui/material/locale';

export const theme = createTheme(
  {
    palette: {
      primary: { main: '#1f4e79' },
      secondary: { main: '#6d4c41' },
      background: { default: '#f5f6f8' },
    },
    shape: { borderRadius: 8 },
  },
  trTR,
);
