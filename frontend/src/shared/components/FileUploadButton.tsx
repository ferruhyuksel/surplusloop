import { Button } from '@mui/material';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import { useRef } from 'react';

interface FileUploadButtonProps {
  label?: string;
  /** Örn: "image/jpeg,image/png" veya "application/pdf" */
  accept?: string;
  disabled?: boolean;
  onSelected: (file: File) => void;
}

/** Dosya seçtirir; yüklemeyi çağıran modül kendi api.ts'inden POST /api/files ile yapar. */
export function FileUploadButton({ label = 'Dosya seç', accept, disabled, onSelected }: FileUploadButtonProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  return (
    <>
      <Button variant="outlined" startIcon={<UploadFileIcon />} disabled={disabled} onClick={() => inputRef.current?.click()}>
        {label}
      </Button>
      <input
        ref={inputRef}
        type="file"
        hidden
        accept={accept}
        onChange={(e) => {
          const file = e.target.files?.[0];
          if (file) onSelected(file);
          e.target.value = '';
        }}
      />
    </>
  );
}
