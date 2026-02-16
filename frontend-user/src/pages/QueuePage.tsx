import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { queueApi } from '../api/queue';
import { useQueueStore } from '../stores/useQueueStore';
import { useQueuePolling } from '../hooks/useQueuePolling';
import { QueueStatus } from '../components/QueueStatus';

export function QueuePage() {
  const { concertId } = useParams<{ concertId: string }>();
  const navigate = useNavigate();
  const { status, setConcertId } = useQueueStore();
  const [entered, setEntered] = useState(false);
  const id = concertId ? Number(concertId) : null;

  useQueuePolling(id, entered);

  useEffect(() => {
    if (id) setConcertId(id);
  }, [id, setConcertId]);

  // ACTIVE 상태이면 좌석 선택 페이지로 이동
  useEffect(() => {
    if (status?.status === 'ACTIVE' && id) {
      const timer = setTimeout(() => {
        navigate(`/seats/${id}`);
      }, 1500);
      return () => clearTimeout(timer);
    }
  }, [status, id, navigate]);

  const handleEnter = async () => {
    if (!id) return;
    try {
      await queueApi.enter(id);
      setEntered(true);
    } catch {
      // ignore
    }
  };

  return (
    <div className="max-w-md mx-auto px-4 py-16">
      <h2 className="text-2xl font-bold text-center mb-8">대기열</h2>

      {!entered ? (
        <div className="text-center">
          <p className="text-gray-600 mb-6">
            대기열에 진입하여 순서를 기다려 주세요.
          </p>
          <button
            onClick={handleEnter}
            className="bg-blue-600 text-white px-8 py-3 rounded-lg font-semibold hover:bg-blue-700 transition"
          >
            대기열 진입
          </button>
        </div>
      ) : status ? (
        <QueueStatus status={status} />
      ) : (
        <div className="text-center text-gray-500">대기열 상태를 확인 중...</div>
      )}
    </div>
  );
}
