/* ==========================================================================
   CAMPUS RIDE - Real-Time WebSocket Client (STOMP over SockJS)
   ========================================================================== */

class CampusSocketClient {
  constructor() {
    this.stompClient = null;
    this.connected = false;
    this.subscriptions = [];
  }

  connect(topicHandlers = {}, onStatusChange = null) {
    if (window.CAMPUS_RIDE_CONFIG.IS_STATIC_GITHUB_PAGES || typeof SockJS === 'undefined' || typeof Stomp === 'undefined') {
      if (onStatusChange) onStatusChange(false);
      return;
    }

    try {
      const socket = new SockJS(window.CAMPUS_RIDE_CONFIG.WS_URL);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = () => {};

      const token = getAuthToken();
      const headers = token ? { Authorization: `Bearer ${token}` } : {};

      this.stompClient.connect(
        headers,
        () => {
          this.connected = true;
          if (onStatusChange) onStatusChange(true);
          Object.entries(topicHandlers).forEach(([topic, handler]) => {
            const sub = this.stompClient.subscribe(topic, (msg) => {
              try {
                handler(JSON.parse(msg.body));
              } catch (e) {}
            });
            this.subscriptions.push(sub);
          });
        },
        () => {
          this.connected = false;
          if (onStatusChange) onStatusChange(false);
          setTimeout(() => this.connect(topicHandlers, onStatusChange), 8000);
        }
      );
    } catch (e) {
      this.connected = false;
      if (onStatusChange) onStatusChange(false);
    }
  }

  disconnect() {
    this.subscriptions.forEach((s) => {
      try { s.unsubscribe(); } catch (e) {}
    });
    this.subscriptions = [];
    if (this.stompClient && this.connected) {
      try { this.stompClient.disconnect(); } catch (e) {}
    }
    this.connected = false;
  }
}

window.campusSocket = new CampusSocketClient();
