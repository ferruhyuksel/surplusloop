import NotificationsIcon from '@mui/icons-material/Notifications';
import { Badge, Box, Button, Divider, IconButton, Menu, MenuItem, Tooltip, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';
import { useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../../shared/auth/authContextValue';
import { fetchNotifications, fetchUnreadCount, markNotificationRead } from '../api';
import type { AppNotification } from '../types';

const POLL_MS = 30_000;

/** Okunmamış rozeti (30 sn polling) + son 5 bildirim menüsü. Props değişmez (Ek E.2). */
export function NotificationBell(): JSX.Element {
  const { isAuthenticated } = useAuth();
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [anchor, setAnchor] = useState<HTMLElement | null>(null);

  const countQuery = useQuery({
    queryKey: ['notifications', 'unread-count'],
    queryFn: fetchUnreadCount,
    enabled: isAuthenticated,
    refetchInterval: POLL_MS,
  });
  const latestQuery = useQuery({
    queryKey: ['notifications', 'latest'],
    queryFn: () => fetchNotifications({ size: 5 }),
    enabled: isAuthenticated && anchor !== null,
  });

  const readMut = useMutation({
    mutationFn: (id: number) => markNotificationRead(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['notifications'] }),
  });

  const open = (n: AppNotification) => {
    if (!n.read) readMut.mutate(n.id);
    setAnchor(null);
    if (n.link) navigate(n.link);
  };

  return (
    <>
      <Tooltip title="Bildirimler">
        <IconButton color="inherit" aria-label="Bildirimler" onClick={(e) => (isAuthenticated ? setAnchor(e.currentTarget) : navigate('/login'))}>
          <Badge badgeContent={isAuthenticated ? countQuery.data ?? 0 : 0} color="error">
            <NotificationsIcon />
          </Badge>
        </IconButton>
      </Tooltip>
      <Menu anchorEl={anchor} open={anchor !== null} onClose={() => setAnchor(null)} slotProps={{ paper: { sx: { width: 360, maxWidth: '95vw' } } }}>
        {latestQuery.data?.content.length === 0 && <MenuItem disabled>Bildiriminiz yok</MenuItem>}
        {latestQuery.data?.content.map((n) => (
          <MenuItem key={n.id} onClick={() => open(n)} sx={{ whiteSpace: 'normal', alignItems: 'flex-start' }}>
            <Box>
              <Typography variant="body2" fontWeight={n.read ? 400 : 700}>{n.title}</Typography>
              <Typography variant="caption" color="text.secondary" display="block">{n.message}</Typography>
              <Typography variant="caption" color="text.disabled">{dayjs(n.createdAt).format('DD.MM.YYYY HH:mm')}</Typography>
            </Box>
          </MenuItem>
        ))}
        <Divider />
        <Box sx={{ textAlign: 'center', py: 0.5 }}>
          <Button component={RouterLink} to="/notifications" size="small" onClick={() => setAnchor(null)}>Tümünü gör</Button>
        </Box>
      </Menu>
    </>
  );
}
