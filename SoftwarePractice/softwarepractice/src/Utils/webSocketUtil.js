import { ref } from "vue";
import { getCookie } from '@/Utils/cookieUtil.js';
import TokenUtil from '@/Utils/tokenUtil.js';
import SockJS from 'sockjs-client/dist/sockjs.min.js';
import Stomp from "stompjs";

class WebSocketClient {
  constructor(options = {}) {
    this.options = {
      endpoint: import.meta.env.VITE_WS_URL || `http://${window.location.hostname}:8081/ws`,
      reconnectDelay: 5000,
      ...options
    };
    
    this.stompClient = null;
    this.reconnectTimer = null;
    this.subscriptions = new Map();
    this.isConnected = ref(false);
    this.connectionAttempts = 0;
    this.maxRetries = 5;
  }

  connect(handler) {
    if (this.isConnected.value) return;
    
    // 检查是否超过最大重试次数
    if (this.connectionAttempts >= this.maxRetries) {
      console.error("达到最大重连次数，停止重连");
      return;
    }
    
    const socket = new SockJS(this.options.endpoint);
    this.stompClient = Stomp.over(socket);
    // 设置STOMP客户端的调试模式为false以减少日志输出
    this.stompClient.debug = () => {}; // 禁用调试日志
    
    const token = getCookie("sands_ACCESS_TOKEN");

    this.stompClient.connect(
      { 
        Authorization: `Bearer ${token}`,
        "X-Client-Type": "web" 
      },
      () => this.#onConnect(handler),
      (error) => this.#onError(error)
    );
  }

  #onConnect(handler) {
    this.isConnected.value = true;
    this.connectionAttempts = 0; // 重置重连次数
    console.log("WebSocket connected");
    
    // 调用组件传入的连接成功后操作
    if (typeof handler === 'function') {
      handler();
    }
    
    // 设置心跳
    this.stompClient.heartbeat.outgoing = 10000;
    this.stompClient.heartbeat.incoming = 10000;
  }

  #onError(error) {
    console.error("Connection error:", error);
    this.connectionAttempts++;
    this.#scheduleReconnect();
  }

  subscribe(destination, handler) {
    if (!this.isConnected.value) {
      console.warn("WebSocket未连接，无法订阅:", destination);
      return;
    }
    
    if (this.subscriptions.has(destination)) {
      console.warn(`已订阅 ${destination}，跳过重复订阅`);
      return;
    }
    
    try {
      const sub = this.stompClient.subscribe(destination, message => {
        try {
          const data = JSON.parse(message.body);
          handler(data);
        } catch (e) {
          console.warn("收到非 JSON 消息:", message.body, e);
        }
      });
      this.subscriptions.set(destination, sub);
    } catch (error) {
      console.error("订阅失败:", destination, error);
    }
  }

  send(destination, headers, body) {
    // 检查连接状态
    if (!this.isConnected.value || !this.stompClient) {
      console.warn("WebSocket未连接，无法发送消息:", destination);
      return;
    }
    
    try {
      this.stompClient.send(destination, headers, JSON.stringify(body));
    } catch (error) {
      console.error("消息发送失败:", destination, error);
    }
  }

  disconnect() {
    this.subscriptions.forEach(sub => {
      try {
        sub.unsubscribe();
      } catch (e) {
        console.warn("取消订阅失败:", e);
      }
    });
    
    this.subscriptions.clear();
    
    if (this.stompClient && this.stompClient.connected) {
      try {
        this.stompClient.disconnect();
      } catch (e) {
        console.warn("断开连接失败:", e);
      }
    }
    
    this.isConnected.value = false;
    window.clearTimeout(this.reconnectTimer);
    this.reconnectTimer = null;
  }

  #scheduleReconnect() {
    this.isConnected.value = false;
    if (!this.reconnectTimer) {
      console.log(`将在 ${this.options.reconnectDelay}ms 后尝试重连 (第${this.connectionAttempts}次)`);
      this.reconnectTimer = window.setTimeout(() => {
        this.connect();
        this.reconnectTimer = null;
      }, this.options.reconnectDelay);
    }
  }
}

// 导出单例实例
export const wsClient = new WebSocketClient();