import type { QueueStatus as QueueStatusType } from '../types';

interface QueueStatusProps {
  status: QueueStatusType;
}

export function QueueStatus({ status }: QueueStatusProps) {
  if (status.status === 'ACTIVE') {
    return (
      <div className="bg-green-50 border border-green-200 rounded-lg p-6 text-center">
        <div className="text-2xl font-bold text-green-600 mb-2">입장 완료!</div>
        <p className="text-gray-600">좌석을 선택해 주세요.</p>
      </div>
    );
  }

  if (status.status === 'NOT_IN_QUEUE') {
    return (
      <div className="bg-gray-50 border border-gray-200 rounded-lg p-6 text-center">
        <p className="text-gray-500">대기열에 진입하지 않았습니다.</p>
      </div>
    );
  }

  const progress = status.totalWaiting > 0
    ? Math.max(0, Math.min(100, ((status.totalWaiting - status.rank) / status.totalWaiting) * 100))
    : 0;

  return (
    <div className="bg-blue-50 border border-blue-200 rounded-lg p-6">
      <div className="text-center mb-4">
        <div className="text-lg font-semibold text-blue-800">대기 중...</div>
        <div className="text-4xl font-bold text-blue-600 my-2">
          {status.rank}
          <span className="text-lg text-gray-500"> / {status.totalWaiting}</span>
        </div>
      </div>

      {/* Progress Bar */}
      <div className="w-full bg-blue-100 rounded-full h-3 mb-3">
        <div
          className="bg-blue-500 h-3 rounded-full transition-all duration-500"
          style={{ width: `${progress}%` }}
        />
      </div>

      <div className="text-center text-sm text-gray-600">
        예상 대기 시간:{' '}
        <span className="font-semibold">
          {status.estimatedWaitSeconds < 60
            ? `${status.estimatedWaitSeconds}초`
            : `${Math.ceil(status.estimatedWaitSeconds / 60)}분`}
        </span>
      </div>
    </div>
  );
}
