import apiClient from './client';
import type { ApiResponse, QueueStatus } from '../types';

export const queueApi = {
  enter: (concertId: number) =>
    apiClient.post<ApiResponse<QueueStatus>>(`/queue/${concertId}/enter`),

  getStatus: (concertId: number) =>
    apiClient.get<ApiResponse<QueueStatus>>(`/queue/${concertId}/status`),
};
