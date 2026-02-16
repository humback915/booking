import { create } from 'zustand';
import type { Seat, SeatHoldResponse } from '../types';

interface BookingState {
  seats: Seat[];
  selectedSeat: Seat | null;
  holdInfo: SeatHoldResponse | null;
  setSeats: (seats: Seat[]) => void;
  updateSeatStatus: (seatId: number, status: string) => void;
  selectSeat: (seat: Seat | null) => void;
  setHoldInfo: (info: SeatHoldResponse | null) => void;
  reset: () => void;
}

export const useBookingStore = create<BookingState>()((set) => ({
  seats: [],
  selectedSeat: null,
  holdInfo: null,
  setSeats: (seats) => set({ seats }),
  updateSeatStatus: (seatId, status) =>
    set((state) => ({
      seats: state.seats.map((s) =>
        s.id === seatId ? { ...s, seatStatus: status } : s
      ),
    })),
  selectSeat: (seat) => set({ selectedSeat: seat }),
  setHoldInfo: (info) => set({ holdInfo: info }),
  reset: () => set({ seats: [], selectedSeat: null, holdInfo: null }),
}));
