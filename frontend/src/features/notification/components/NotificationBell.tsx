import { Badge, IconButton, Tooltip } from '@mui/material';
import NotificationsIcon from '@mui/icons-material/Notifications';
import { Link as RouterLink } from 'react-router-dom';

// features/notification/components/NotificationBell.tsx (Polat) — KİT PLACEHOLDER. Props değişmez (Ek E.2).
// Final: okunmamış rozeti, 30 sn polling, son 5 bildirim menüsü.
export function NotificationBell(): JSX.Element {
  return (
    <Tooltip title="Bildirimler">
      <IconButton color="inherit" component={RouterLink} to="/notifications">
        <Badge badgeContent={0} color="error">
          <NotificationsIcon />
        </Badge>
      </IconButton>
    </Tooltip>
  );
}
