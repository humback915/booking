import { useEffect, useRef } from 'react';
import { queueApi } from '../api/queue';
import { useQueueStore } from '../stores/useQueueStore';

export function useQueuePolling(concertId: number | null, enabled: boolean) {
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const { setStatus } = useQueueStore();

  useEffect(() => {
    if (!enabled || !concertId) {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
      return;
    }

    const poll = async () => {
      try {
        const res = await queueApi.getStatus(concertId);
        const data = res.data.data;
        setStatus(data);

        // ACTIVE이면 polling 중지
        if (data.status === 'ACTIVE') {
          if (intervalRef.current) {
            clearInterval(intervalRef.current);
            intervalRef.current = null;
          }
        }
      } catch {
        // polling 실패 시 무시
      }
    };

    poll();
    intervalRef.current = setInterval(poll, 3000);

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    };
  }, [concertId, enabled, setStatus]);
}
