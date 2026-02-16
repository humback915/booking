import { create } from 'zustand';
import type { QueueStatus } from '../types';

interface QueueState {
  status: QueueStatus | null;
  concertId: number | null;
  setStatus: (status: QueueStatus) => void;
  setConcertId: (id: number) => void;
  reset: () => void;
}

export const useQueueStore = create<QueueState>()((set) => ({
  status: null,
  concertId: null,
  setStatus: (status) => set({ status }),
  setConcertId: (id) => set({ concertId: id }),
  reset: () => set({ status: null, concertId: null }),
}));
