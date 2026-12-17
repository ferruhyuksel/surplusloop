import { MenuItem, TextField, type TextFieldProps } from '@mui/material';
import { forwardRef } from 'react';
import { COMPANY_TYPE_LABELS, type CompanyType } from '../types';

/** react-hook-form register() ile kullanılabilen şirket tipi seçici. */
export const CompanyTypeSelect = forwardRef<HTMLDivElement, TextFieldProps>(function CompanyTypeSelect(props, ref) {
  return (
    <TextField select label="Şirket tipi" {...props} ref={ref}>
      {(Object.keys(COMPANY_TYPE_LABELS) as CompanyType[]).map((t) => (
        <MenuItem key={t} value={t}>{COMPANY_TYPE_LABELS[t]}</MenuItem>
      ))}
    </TextField>
  );
});
