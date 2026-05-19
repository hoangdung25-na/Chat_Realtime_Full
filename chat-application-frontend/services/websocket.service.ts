class WebSocketService {
  private ws: WebSocket | null = null;
  private messageCallback: ((message: any) => void) | null = null;

  connect(token: string, onConnected?: () => void) {
    // Kết nối trực tiếp đến Quarkus WebSocket
    // Code mới tự động nhận từ file .env, nếu không có thì mới dự phòng về localhost:
    this.ws = new WebSocket(process.env.NEXT_PUBLIC_WS_URL || 'ws://localhost:8080/ws');

    this.ws.onopen = () => {
      console.log('[WebSocket] Connected. Sending authentication...');
      // Gửi token xác thực ngay khi mở kết nối
      this.ws?.send(`AUTH: ${token}`);
    };

    this.ws.onmessage = (event) => {
      const data = event.data;

      // Xử lý tin nhắn hệ thống (Server xác thực thành công)
      if (typeof data === 'string' && data.startsWith('SERVER_MSG:')) {
        console.log('[WebSocket]', data);
        if (data.includes('Authentication successful!')) {
          onConnected?.();
        }
        return;
      }

      // Xử lý tin nhắn chat (Dạng JSON)
      try {
        const message = JSON.parse(data);
        if (this.messageCallback) {
          this.messageCallback(message);
        }
      } catch (error) {
        console.error('[WebSocket] Failed to parse message', error);
      }
    };

    this.ws.onerror = (error) => {
      console.error('[WebSocket] Error:', error);
    };

    this.ws.onclose = () => {
      console.log('[WebSocket] Disconnected');
    };
  }

  // Đăng ký hàm nhận tin nhắn chat
  subscribeToMessages(callback: (message: any) => void) {
    this.messageCallback = callback;
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
  }
}

export const websocketService = new WebSocketService();