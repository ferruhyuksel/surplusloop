import DeleteIcon from '@mui/icons-material/Delete';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import {
  Alert,
  Box,
  Button,
  Grid,
  IconButton,
  Paper,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { deleteListingPhoto, uploadListingPhoto } from '../api';

interface PhotoItem {
  id: number;
  url: string;
}

interface PhotoUploaderProps {
  listingId?: number;
  photos: PhotoItem[];
  onChange: (photos: PhotoItem[]) => void;
  disabled?: boolean;
}

const MAX_PHOTOS = 8;

export function PhotoUploader({
  listingId,
  photos,
  onChange,
  disabled = false,
}: PhotoUploaderProps): JSX.Element {
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSelect = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file || !listingId) return;
    if (photos.length >= MAX_PHOTOS) {
      setError(`En fazla ${MAX_PHOTOS} fotoğraf yüklenebilir.`);
      return;
    }
    setError(null);
    setUploading(true);
    try {
      const uploaded = await uploadListingPhoto(listingId, file);
      onChange([...photos, uploaded]);
    } catch {
      setError('Fotoğraf yüklenemedi. Dosya tipini (JPG/PNG) ve boyutunu (maks. 5 MB) kontrol edin.');
    } finally {
      setUploading(false);
      event.target.value = '';
    }
  };

  const handleRemove = async (photoId: number) => {
    if (!listingId) return;
    setError(null);
    try {
      await deleteListingPhoto(listingId, photoId);
      onChange(photos.filter((p) => p.id !== photoId));
    } catch {
      setError('Fotoğraf silinemedi.');
    }
  };

  return (
    <Box>
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}
      {!listingId ? (
        <Alert severity="info">
          Fotoğraf yükleyebilmek için önce ilanı &quot;Taslak Kaydet&quot; ile oluşturun.
        </Alert>
      ) : (
        <Button
          component="label"
          variant="outlined"
          startIcon={<UploadFileIcon />}
          disabled={disabled || uploading || photos.length >= MAX_PHOTOS}
        >
          {uploading ? 'Yükleniyor...' : `Fotoğraf Ekle (${photos.length}/${MAX_PHOTOS})`}
          <input type="file" accept="image/jpeg,image/png" hidden onChange={handleSelect} />
        </Button>
      )}

      <Grid container spacing={2} mt={1}>
        {photos.map((photo, index) => (
          <Grid item xs={6} sm={4} md={3} key={photo.id}>
            <Paper variant="outlined" sx={{ position: 'relative', overflow: 'hidden', borderRadius: 2 }}>
              <Box
                component="img"
                src={photo.url}
                alt={`İlan fotoğrafı ${index + 1}`}
                sx={{ width: '100%', height: 120, objectFit: 'cover', display: 'block' }}
              />
              {index === 0 && (
                <Typography
                  variant="caption"
                  sx={{
                    position: 'absolute',
                    left: 6,
                    bottom: 6,
                    px: 0.75,
                    borderRadius: 1,
                    bgcolor: 'rgba(0,0,0,0.65)',
                    color: 'common.white',
                  }}
                >
                  Kapak
                </Typography>
              )}
              {!disabled && (
                <IconButton
                  size="small"
                  color="error"
                  aria-label="Fotoğrafı sil"
                  onClick={() => handleRemove(photo.id)}
                  sx={{
                    position: 'absolute',
                    right: 4,
                    top: 4,
                    bgcolor: 'rgba(255,255,255,0.85)',
                  }}
                >
                  <DeleteIcon fontSize="small" />
                </IconButton>
              )}
            </Paper>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
}
