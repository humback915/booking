import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { concertApi } from '../api/concert';
import { bookingApi } from '../api/booking';
import { useBookingStore } from '../stores/useBookingStore';
import { useSeatSSE } from '../hooks/useSeatSSE';
import { SeatGrid } from '../components/SeatGrid';
import type { Seat } from '../types';

export function SeatSelectionPage() {
  const { concertId } = useParams<{ concertId: string }>();
  const navigate = useNavigate();
  const id = concertId ? Number(concertId) : null;
  const { seats, setSeats, selectedSeat, selectSeat, holdInfo, setHoldInfo } =
    useBookingStore();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useSeatSSE(id);

  useEffect(() => {
    if (!id) return;
    concertApi.getSeats(id).then((res) => setSeats(res.data.data));
  }, [id, setSeats]);

  const handleSelect = (seat: Seat) => {
    selectSeat(seat);
  };

  const handleHold = async () => {
    if (!id || !selectedSeat) return;
    setLoading(true);
    setError('');
    try {
      const res = await bookingApi.holdSeat(id, selectedSeat.id);
      setHoldInfo(res.data.data);
    } catch {
      setError('좌석 선점에 실패했습니다. 다른 좌석을 선택해 주세요.');
      selectSeat(null);
    } finally {
      setLoading(false);
    }
  };

  const handleRelease = async () => {
    if (!id || !selectedSeat) return;
    try {
      await bookingApi.releaseSeat(id, selectedSeat.id);
      selectSeat(null);
      setHoldInfo(null);
    } catch {
      // ignore
    }
  };

  const handlePayment = () => {
    if (!holdInfo) return;
    navigate(`/payment/${id}?reservationId=${holdInfo.reservationId}`);
  };

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <h2 className="text-2xl font-bold mb-6">좌석 선택</h2>

      {error && (
        <div className="bg-red-50 text-red-600 p-3 rounded text-sm mb-4">{error}</div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* 좌석 그리드 */}
        <div className="lg:col-span-2 bg-white rounded-lg shadow p-6">
          {seats.length > 0 ? (
            <SeatGrid
              seats={seats}
              selectedSeatId={selectedSeat?.id ?? null}
              onSelect={handleSelect}
            />
          ) : (
            <div className="text-center text-gray-500 py-16">좌석 정보를 불러오는 중...</div>
          )}
        </div>

        {/* 선택 정보 패널 */}
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="font-semibold mb-4">선택한 좌석</h3>
          {selectedSeat ? (
            <div className="space-y-3">
              <div className="text-sm">
                <span className="text-gray-500">좌석:</span>{' '}
                {selectedSeat.rowNum}행 {selectedSeat.seatNum}번
              </div>
              <div className="text-sm">
                <span className="text-gray-500">구역:</span>{' '}
                {selectedSeat.sectionLabel}
              </div>

              {holdInfo ? (
                <div className="space-y-2 mt-4">
                  <div className="bg-green-50 text-green-700 p-3 rounded text-sm">
                    좌석이 선점되었습니다!
                  </div>
                  <div className="text-xs text-gray-500">
                    만료: {new Date(holdInfo.expiresAt).toLocaleTimeString('ko-KR')}
                  </div>
                  <button
                    onClick={handlePayment}
                    className="w-full bg-blue-600 text-white py-2.5 rounded-lg font-semibold hover:bg-blue-700 transition"
                  >
                    결제하기
                  </button>
                  <button
                    onClick={handleRelease}
                    className="w-full border border-gray-300 py-2 rounded-lg text-sm hover:bg-gray-50"
                  >
                    선택 취소
                  </button>
                </div>
              ) : (
                <button
                  onClick={handleHold}
                  disabled={loading}
                  className="w-full bg-blue-600 text-white py-2.5 rounded-lg font-semibold hover:bg-blue-700 transition disabled:opacity-50 mt-4"
                >
                  {loading ? '선점 중...' : '좌석 선점'}
                </button>
              )}
            </div>
          ) : (
            <p className="text-sm text-gray-500">좌석을 선택해 주세요.</p>
          )}
        </div>
      </div>
    </div>
  );
}
