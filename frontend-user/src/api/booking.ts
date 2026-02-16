import apiClient from './client';
import type { ApiResponse, SeatHoldResponse } from '../types';

export const bookingApi = {
  holdSeat: (concertId: number, seatId: number, price?: number) =>
    apiClient.post<ApiResponse<SeatHoldResponse>>(
      `/booking/concerts/${concertId}/seats/${seatId}/hold`,
      { price }
    ),

  releaseSeat: (concertId: number, seatId: number) =>
    apiClient.post<ApiResponse<void>>(
      `/booking/concerts/${concertId}/seats/${seatId}/release`
    ),

  confirmBooking: (reservationId: number, paymentMethod: string) =>
    apiClient.post<ApiResponse<void>>('/booking/confirm', {
      reservationId,
      paymentMethod,
    }),

  cancelReservation: (reservationId: number) =>
    apiClient.post<ApiResponse<void>>(`/booking/reservations/${reservationId}/cancel`),
};
