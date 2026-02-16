import { Link } from 'react-router-dom';

export function HomePage() {
  return (
    <div className="max-w-4xl mx-auto px-4 py-16 text-center">
      <h1 className="text-4xl font-bold text-gray-900 mb-4">
        Concert Booking
      </h1>
      <p className="text-lg text-gray-600 mb-8">
        실시간 대기열 시스템으로 공정한 티켓 예매를 경험하세요.
      </p>
      <div className="flex gap-4 justify-center">
        <Link
          to="/concerts"
          className="bg-blue-600 text-white px-8 py-3 rounded-lg text-lg font-semibold hover:bg-blue-700 transition"
        >
          콘서트 둘러보기
        </Link>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mt-16">
        <div className="p-6 bg-white rounded-lg shadow">
          <div className="text-3xl mb-3">&#9201;</div>
          <h3 className="font-semibold text-lg mb-2">실시간 대기열</h3>
          <p className="text-sm text-gray-600">
            Redis 기반 대기열로 순서대로 입장하세요.
          </p>
        </div>
        <div className="p-6 bg-white rounded-lg shadow">
          <div className="text-3xl mb-3">&#128186;</div>
          <h3 className="font-semibold text-lg mb-2">실시간 좌석 현황</h3>
          <p className="text-sm text-gray-600">
            SSE로 좌석 상태를 실시간으로 확인하세요.
          </p>
        </div>
        <div className="p-6 bg-white rounded-lg shadow">
          <div className="text-3xl mb-3">&#128274;</div>
          <h3 className="font-semibold text-lg mb-2">분산 락 좌석 선점</h3>
          <p className="text-sm text-gray-600">
            Redisson 분산 락으로 안전한 좌석 선점을 보장합니다.
          </p>
        </div>
      </div>
    </div>
  );
}
