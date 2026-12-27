import { useEffect, useRef, useState } from 'react';

export function useMatchSocket(matchId, { onBall, onCommentary, onChat, onLeaderboard }) {
  const [connected, setConnected] = useState(false);
  const lastSeqRef = useRef(0);
  const wsRef = useRef(null);
  const reconnectTimerRef = useRef(null);

  useEffect(() => {
    let isMounted = true;
    lastSeqRef.current = 0;

    function connect() {
      if (!isMounted) return;
      const BASE_HOST = import.meta.env.VITE_API_URL || 'http://localhost:8080';
      const WS_HOST = BASE_HOST.replace(/^http/, 'ws');
      const wsUrl = `${WS_HOST}/ws?matchId=${encodeURIComponent(matchId)}&since=${lastSeqRef.current}`;

      const ws = new WebSocket(wsUrl);
      wsRef.current = ws;

      ws.onopen = () => {
        if (isMounted) setConnected(true);
      };

      ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          if (data.type === 'ball') {
            if (data.seq > lastSeqRef.current) {
              lastSeqRef.current = data.seq;
              onBall?.(data);
            }
          } else if (data.type === 'commentary') {
            onCommentary?.(data);
          } else if (data.type === 'chat') {
            onChat?.(data);
          } else if (data.type === 'leaderboard') {
            onLeaderboard?.(data.leaderboard);
          }
        } catch (err) {
          console.error('WS parse error:', err);
        }
      };

      ws.onclose = () => {
        if (isMounted) {
          setConnected(false);
          reconnectTimerRef.current = setTimeout(connect, 1500);
        }
      };

      ws.onerror = () => {
        ws.close();
      };
    }

    connect();

    return () => {
      isMounted = false;
      clearTimeout(reconnectTimerRef.current);
      wsRef.current?.close();
    };
  }, [matchId]);

  return { connected };
}
