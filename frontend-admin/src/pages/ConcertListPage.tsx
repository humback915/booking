import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import apiClient from '../api/client';

interface Concert {
  id: number;
  title: string;
  artist: string;
  genre: string;
  concertStatus: string;
  startDate: string;
}

export function ConcertListPage() {
  const [concerts, setConcerts] = useState<Concert[]>([]);

  useEffect(() => {
    apiClient
      .get('/concerts', { params: { size: 50 } })
      .then((res) => setConcerts(res.data.data.concerts || []))
      .catch(() => {});
  }, []);

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold">콘서트 관리</h2>
        <Link
          to="/concerts/new"
          className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700"
        >
          새 콘서트
        </Link>
      </div>

      <div className="bg-white rounded-lg shadow overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b">
            <tr>
              <th className="text-left px-4 py-3">ID</th>
              <th className="text-left px-4 py-3">제목</th>
              <th className="text-left px-4 py-3">아티스트</th>
              <th className="text-left px-4 py-3">장르</th>
              <th className="text-left px-4 py-3">상태</th>
              <th className="text-left px-4 py-3">공연일</th>
            </tr>
          </thead>
          <tbody>
            {concerts.map((c) => (
              <tr key={c.id} className="border-b hover:bg-gray-50">
                <td className="px-4 py-3">{c.id}</td>
                <td className="px-4 py-3 font-medium">{c.title}</td>
                <td className="px-4 py-3">{c.artist}</td>
                <td className="px-4 py-3">{c.genre}</td>
                <td className="px-4 py-3">
                  <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
                    {c.concertStatus}
                  </span>
                </td>
                <td className="px-4 py-3">
                  {new Date(c.startDate).toLocaleDateString('ko-KR')}
                </td>
              </tr>
            ))}
            {concerts.length === 0 && (
              <tr>
                <td colSpan={6} className="px-4 py-8 text-center text-gray-500">
                  등록된 콘서트가 없습니다.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
