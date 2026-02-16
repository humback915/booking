import apiClient from './client';
import type { ApiResponse, ConcertDetail, CursorResponse, Seat } from '../types';

export const concertApi = {
  getList: (params?: Record<string, string | number | boolean>) =>
    apiClient.get<ApiResponse<CursorResponse>>('/concerts', { params }),

  getDetail: (id: number) =>
    apiClient.get<ApiResponse<ConcertDetail>>(`/concerts/${id}`),

  getSeats: (concertId: number) =>
    apiClient.get<ApiResponse<Seat[]>>(`/concerts/${concertId}/seats`),
};
