export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
}

export interface Concert {
  id: number;
  title: string;
  artist: string;
  posterUrl: string;
  genre: string;
  concertStatus: string;
  startDate: string;
  bookingStartAt: string;
  viewCount: number;
  minPrice: number;
  maxPrice: number;
}

export interface ConcertDetail {
  id: number;
  title: string;
  artist: string;
  description: string;
  posterUrl: string;
  genre: string;
  concertStatus: string;
  startDate: string;
  endDate: string;
  bookingStartAt: string;
  bookingEndAt: string;
  viewCount: number;
  minPrice: number;
  maxPrice: number;
  venueName: string;
  hallName: string;
  totalSeats: number;
  sections: SectionInfo[];
}

export interface SectionInfo {
  sectionLabel: string;
  rowStart: number;
  rowEnd: number;
  price: number;
  color: string;
}

export interface Seat {
  id: number;
  concertId: number;
  rowNum: number;
  seatNum: number;
  xCoord: number;
  yCoord: number;
  sectionLabel: string;
  seatStatus: string;
}

export interface CursorResponse {
  concerts: Concert[];
  hasNext: boolean;
  nextCursorId: number | null;
  nextCursorValue: string | null;
}

export interface QueueStatus {
  status: 'WAITING' | 'ACTIVE' | 'NOT_IN_QUEUE';
  rank: number;
  totalWaiting: number;
  estimatedWaitSeconds: number;
}

export interface SeatHoldResponse {
  reservationId: number;
  seatId: number;
  status: string;
  expiresAt: string;
}

export interface SeatStatusMessage {
  seatId: number;
  status: string;
  userId: number;
  action: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  userId: number;
  name: string;
  role: string;
}

export interface User {
  userId: number;
  name: string;
  role: string;
  accessToken: string;
}
