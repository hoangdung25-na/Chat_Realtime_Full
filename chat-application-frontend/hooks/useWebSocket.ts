import { useEffect, useState, useRef } from 'react';
import { websocketService } from '@/services/websocket.service';

export const useWebSocket = (onMessage?: (message: any) => void) => {
  const [connected, setConnected] = useState(false);
  const onMessageRef = useRef(onMessage);

  // Update ref khi callback thay đổi
  useEffect(() => {
    onMessageRef.current = onMessage;
  }, [onMessage]);

  useEffect(() => {
    const token = localStorage.getItem('accessToken');
    if (!token) return;

    // Đăng ký lắng nghe tin nhắn mới
    websocketService.subscribeToMessages((message) => {
      onMessageRef.current?.(message);
    });

    // Bắt đầu kết nối
    websocketService.connect(token, () => {
      setConnected(true);
    });

    // Cleanup khi component unmount
    return () => {
      websocketService.disconnect();
      setConnected(false);
    };
  }, []); // Chỉ chạy 1 lần lúc mount

  return { connected };
};