import { useEffect, useRef } from 'react';
import { useBookingStore } from '../stores/useBookingStore';
import type { SeatStatusMessage } from '../types';

export function useSeatSSE(concertId: number | null) {
  const eventSourceRef = useRef<EventSource | null>(null);
  const { updateSeatStatus } = useBookingStore();

  useEffect(() => {
    if (!concertId) return;

    const es = new EventSource(
      `/api/v1/booking/concerts/${concertId}/seats/stream`
    );
    eventSourceRef.current = es;

    es.addEventListener('seat-update', (event: MessageEvent) => {
      const data: SeatStatusMessage = JSON.parse(event.data);
      updateSeatStatus(data.seatId, data.status);
    });

    es.onerror = () => {
      es.close();
      // 3초 후 재연결
      setTimeout(() => {
        if (eventSourceRef.current === es) {
          eventSourceRef.current = null;
        }
      }, 3000);
    };

    return () => {
      es.close();
      eventSourceRef.current = null;
    };
  }, [concertId, updateSeatStatus]);
}
