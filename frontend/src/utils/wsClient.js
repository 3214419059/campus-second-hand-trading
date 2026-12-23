import bus from '../components/common/bus';
import { getUserToken } from './auth';
import { WS_CHAT_URL } from './campus';

/**
 * 全站共享 WebSocket 单例客户端：
 * 登录后自动维持连接，实时接收新咨询私信、议价更新、新订单与新评价提醒
 */
class CampusWsClient {
  constructor() {
    this.ws = null;
    this.connected = false;
    this.pingTimer = null;
    this.reconnectTimer = null;
    this.manualClosed = false;
  }

  connect() {
    const token = getUserToken();
    if (!token) return;
    if (this.ws && (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING)) {
      return;
    }
    this.manualClosed = false;
    try {
      const ws = new WebSocket(`${WS_CHAT_URL}?token=${encodeURIComponent(token)}`);
      this.ws = ws;

      ws.onopen = () => {
        this.connected = true;
        bus.$emit('ws-status', true);
        this.startPing();
      };

      ws.onmessage = (event) => {
        try {
          const payload = JSON.parse(event.data);
          if (payload.type === 'CHAT_MESSAGE' && payload.data) {
            bus.$emit('ws-chat-message', payload.data);
          } else if (payload.type === 'CHAT_MESSAGE_UPDATED' && payload.data) {
            bus.$emit('ws-chat-updated', payload.data);
          } else if (payload.type === 'NOTIFICATION' && payload.data) {
            bus.$emit('ws-notification', payload.data);
          } else if (payload.type === 'FORCE_LOGOUT') {
            this.disconnect();
            bus.$emit('force-logout', payload.reason || '您的账号已被管理员封禁，已强制下线');
          } else if (payload.type === 'ERROR' && payload.msg) {
            bus.$emit('ws-error', payload.msg);
          }
        } catch (e) {}
      };

      ws.onclose = (event) => {
        this.connected = false;
        this.ws = null;
        this.stopPing();
        bus.$emit('ws-status', false);
        // 1008 (POLICY_VIOLATION) 表示 Token 已被拉黑或账号被封禁，停止无效重连
        if (event && event.code === 1008) {
          this.manualClosed = true;
          return;
        }
        if (!this.manualClosed && getUserToken()) {
          if (this.reconnectTimer) clearTimeout(this.reconnectTimer);
          this.reconnectTimer = setTimeout(() => this.connect(), 4000);
        }
      };

      ws.onerror = () => {
        this.connected = false;
        bus.$emit('ws-status', false);
      };
    } catch (e) {
      this.connected = false;
    }
  }

  disconnect() {
    this.manualClosed = true;
    this.stopPing();
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    if (this.ws) {
      try {
        this.ws.close();
      } catch (e) {}
      this.ws = null;
    }
    this.connected = false;
    bus.$emit('ws-status', false);
  }

  sendJson(payload) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(payload));
      return true;
    }
    return false;
  }

  isConnected() {
    return this.connected && this.ws && this.ws.readyState === WebSocket.OPEN;
  }

  startPing() {
    this.stopPing();
    this.pingTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.ws.send('PING');
      }
    }, 30000);
  }

  stopPing() {
    if (this.pingTimer) {
      clearInterval(this.pingTimer);
      this.pingTimer = null;
    }
  }
}

const wsClient = new CampusWsClient();
export default wsClient;
