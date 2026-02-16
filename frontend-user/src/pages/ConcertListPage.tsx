import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { concertApi } from '../api/concert';
import type { Concert } from '../types';

export function ConcertListPage() {
  const [concerts, setConcerts] = useState<Concert[]>([]);
  const [hasNext, setHasNext] = useState(false);
  const [cursorId, setCursorId] = useState<number | null>(null);
  const [cursorValue, setCursorValue] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const loadConcerts = async (append = false) => {
    setLoading(true);
    try {
      const params: Record<string, string | number> = { size: 12 };
      if (append && cursorId && cursorValue) {
        params.cursorId = cursorId;
        params.cursorValue = cursorValue;
      }
      const res = await concertApi.getList(params);
      const data = res.data.data;
      setConcerts(append ? [...concerts, ...data.concerts] : data.concerts);
      setHasNext(data.hasNext);
      setCursorId(data.nextCursorId);
      setCursorValue(data.nextCursorValue);
    } catch {
      // ignore
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadConcerts();
  }, []);

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <h2 className="text-2xl font-bold mb-6">콘서트 목록</h2>

      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        {concerts.map((concert) => (
          <Link
            key={concert.id}
            to={`/concerts/${concert.id}`}
            className="bg-white rounded-lg shadow hover:shadow-lg transition overflow-hidden"
          >
            <div className="h-48 bg-gradient-to-br from-blue-400 to-purple-500 flex items-center justify-center">
              {concert.posterUrl ? (
                <img
                  src={concert.posterUrl}
                  alt={concert.title}
                  className="w-full h-full object-cover"
                />
              ) : (
                <span className="text-white text-4xl">&#127926;</span>
              )}
            </div>
            <div className="p-4">
              <h3 className="font-semibold text-sm truncate">{concert.title}</h3>
              <p className="text-xs text-gray-500 mt-1">{concert.artist}</p>
              <div className="flex justify-between items-center mt-3">
                <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
                  {concert.genre}
                </span>
                <span className="text-xs text-gray-500">
                  {concert.minPrice?.toLocaleString()}원~
                </span>
              </div>
            </div>
          </Link>
        ))}
      </div>

      {hasNext && (
        <div className="text-center mt-8">
          <button
            onClick={() => loadConcerts(true)}
            disabled={loading}
            className="bg-white border border-gray-300 px-6 py-2 rounded-lg text-sm hover:bg-gray-50 disabled:opacity-50"
          >
            {loading ? '로딩 중...' : '더 보기'}
          </button>
        </div>
      )}

      {!loading && concerts.length === 0 && (
        <p className="text-center text-gray-500 py-16">등록된 콘서트가 없습니다.</p>
      )}
    </div>
  );
}
