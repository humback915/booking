import { useState } from 'react';
import { useParams, useSearchParams, useNavigate } from 'react-router-dom';
import { bookingApi } from '../api/booking';

const PAYMENT_METHODS = [
  { value: 'CARD', label: '신용카드' },
  { value: 'ACCOUNT', label: '계좌이체' },
  { value: 'VIRTUAL_ACCOUNT', label: '가상계좌' },
  { value: 'MOBILE', label: '휴대폰 결제' },
];

export function PaymentPage() {
  const { concertId } = useParams<{ concertId: string }>();
  const [searchParams] = useSearchParams();
  const reservationId = searchParams.get('reservationId');
  const navigate = useNavigate();
  const [method, setMethod] = useState('CARD');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const handlePayment = async () => {
    if (!reservationId) return;
    setLoading(true);
    setError('');
    try {
      await bookingApi.confirmBooking(Number(reservationId), method);
      setSuccess(true);
    } catch {
      setError('결제에 실패했습니다. 다시 시도해 주세요.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div className="max-w-md mx-auto px-4 py-16 text-center">
        <div className="text-5xl mb-4">&#10003;</div>
        <h2 className="text-2xl font-bold text-green-600 mb-2">예매 완료!</h2>
        <p className="text-gray-600 mb-6">결제가 성공적으로 처리되었습니다.</p>
        <button
          onClick={() => navigate('/concerts')}
          className="bg-blue-600 text-white px-6 py-2.5 rounded-lg hover:bg-blue-700 transition"
        >
          콘서트 목록으로
        </button>
      </div>
    );
  }

  return (
    <div className="max-w-md mx-auto px-4 py-16">
      <h2 className="text-2xl font-bold text-center mb-8">결제</h2>

      {error && (
        <div className="bg-red-50 text-red-600 p-3 rounded text-sm mb-4">{error}</div>
      )}

      <div className="bg-white rounded-lg shadow p-6 space-y-6">
        <div>
          <h3 className="font-semibold mb-3">결제 수단 선택</h3>
          <div className="grid grid-cols-2 gap-3">
            {PAYMENT_METHODS.map((pm) => (
              <button
                key={pm.value}
                onClick={() => setMethod(pm.value)}
                className={`border rounded-lg p-3 text-sm transition ${
                  method === pm.value
                    ? 'border-blue-500 bg-blue-50 text-blue-700'
                    : 'border-gray-200 hover:border-gray-300'
                }`}
              >
                {pm.label}
              </button>
            ))}
          </div>
        </div>

        <button
          onClick={handlePayment}
          disabled={loading}
          className="w-full bg-blue-600 text-white py-3 rounded-lg font-semibold hover:bg-blue-700 transition disabled:opacity-50"
        >
          {loading ? '결제 처리 중...' : '결제하기'}
        </button>

        <button
          onClick={() => navigate(`/seats/${concertId}`)}
          className="w-full border border-gray-300 py-2 rounded-lg text-sm hover:bg-gray-50"
        >
          좌석 선택으로 돌아가기
        </button>
      </div>
    </div>
  );
}
