import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { concertApi } from '../api/concert';
import { useAuthStore } from '../stores/useAuthStore';
import type { ConcertDetail } from '../types';

export function ConcertDetailPage() {
  const { id } = useParams<{ id: string }>();
  const [concert, setConcert] = useState<ConcertDetail | null>(null);
  const { user } = useAuthStore();
  const navigate = useNavigate();

  useEffect(() => {
    if (!id) return;
    concertApi.getDetail(Number(id)).then((res) => setConcert(res.data.data));
  }, [id]);

  const handleBooking = () => {
    if (!user) {
      navigate('/login');
      return;
    }
    navigate(`/queue/${id}`);
  };

  if (!concert) {
    return <div className="text-center py-16 text-gray-500">로딩 중...</div>;
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* 포스터 */}
        <div className="h-80 bg-gradient-to-br from-blue-400 to-purple-500 rounded-lg flex items-center justify-center">
          {concert.posterUrl ? (
            <img
              src={concert.posterUrl}
              alt={concert.title}
              className="w-full h-full object-cover rounded-lg"
            />
          ) : (
            <span className="text-white text-6xl">&#127926;</span>
          )}
        </div>

        {/* 정보 */}
        <div>
          <span className="text-sm bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
            {concert.genre}
          </span>
          <h1 className="text-2xl font-bold mt-2">{concert.title}</h1>
          <p className="text-gray-600 mt-1">{concert.artist}</p>

          <div className="mt-6 space-y-3 text-sm">
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500">공연장</span>
              <span>{concert.venueName} {concert.hallName}</span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500">공연일시</span>
              <span>{new Date(concert.startDate).toLocaleDateString('ko-KR')}</span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500">예매 오픈</span>
              <span>{new Date(concert.bookingStartAt).toLocaleString('ko-KR')}</span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500">가격</span>
              <span>
                {concert.minPrice?.toLocaleString()}원 ~ {concert.maxPrice?.toLocaleString()}원
              </span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500">총 좌석수</span>
              <span>{concert.totalSeats}석</span>
            </div>
          </div>

          {/* 구역 정보 */}
          {concert.sections && concert.sections.length > 0 && (
            <div className="mt-4">
              <h3 className="text-sm font-semibold mb-2">구역별 가격</h3>
              <div className="flex flex-wrap gap-2">
                {concert.sections.map((section) => (
                  <span
                    key={section.sectionLabel}
                    className="text-xs px-2 py-1 rounded border"
                    style={{ borderColor: section.color, color: section.color }}
                  >
                    {section.sectionLabel} {section.price.toLocaleString()}원
                  </span>
                ))}
              </div>
            </div>
          )}

          <button
            onClick={handleBooking}
            className="w-full mt-6 bg-blue-600 text-white py-3 rounded-lg font-semibold hover:bg-blue-700 transition"
          >
            예매하기
          </button>
        </div>
      </div>

      {concert.description && (
        <div className="mt-8">
          <h2 className="text-lg font-semibold mb-3">공연 소개</h2>
          <p className="text-gray-600 text-sm leading-relaxed whitespace-pre-line">
            {concert.description}
          </p>
        </div>
      )}
    </div>
  );
}
