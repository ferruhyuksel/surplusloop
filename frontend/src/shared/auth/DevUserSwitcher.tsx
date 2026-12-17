import { MenuItem, TextField } from '@mui/material';
import { DEV_USERS } from './devUsers';
import { useAuth } from './authContextValue';

/** Sadece dev modunda Navbar'da görünür: Ek D demo kullanıcıları arasında geçiş. */
export function DevUserSwitcher() {
  const { user, switchDevUser } = useAuth();

  return (
    <TextField
      select
      size="small"
      label="Dev kullanıcı"
      value={user ? String(user.id) : ''}
      onChange={(e) => {
        const selected = DEV_USERS.find((u) => String(u.id) === e.target.value) ?? null;
        switchDevUser(selected);
      }}
      sx={{ minWidth: 220, bgcolor: 'background.paper', borderRadius: 1 }}
    >
      <MenuItem value="">
        <em>Misafir (giriş yok)</em>
      </MenuItem>
      {DEV_USERS.map((u) => (
        <MenuItem key={u.id} value={String(u.id)}>
          #{u.id} {u.fullName} — {u.roles.join(', ')}
        </MenuItem>
      ))}
    </TextField>
  );
}
