import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

const GENRES = [
  'KPOP', 'CONCERT', 'MUSICAL', 'THEATER',
  'CLASSIC', 'SPORTS', 'FESTIVAL', 'EXHIBITION',
];

export function ConcertFormPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: '',
    artist: '',
    description: '',
    genre: 'CONCERT',
    startDate: '',
    endDate: '',
    bookingStartAt: '',
    bookingEndAt: '',
  });

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // TODO: POST /api/v1/concerts (admin API)
    alert('콘서트 등록 API 연동 예정');
    navigate('/concerts');
  };

  return (
    <div>
      <h2 className="text-2xl font-bold mb-6">콘서트 등록</h2>
      <form onSubmit={handleSubmit} className="max-w-2xl bg-white rounded-lg shadow p-6 space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">제목</label>
          <input
            name="title"
            value={form.title}
            onChange={handleChange}
            className="w-full border rounded px-3 py-2 text-sm"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">아티스트</label>
          <input
            name="artist"
            value={form.artist}
            onChange={handleChange}
            className="w-full border rounded px-3 py-2 text-sm"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">장르</label>
          <select
            name="genre"
            value={form.genre}
            onChange={handleChange}
            className="w-full border rounded px-3 py-2 text-sm"
          >
            {GENRES.map((g) => (
              <option key={g} value={g}>{g}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">설명</label>
          <textarea
            name="description"
            value={form.description}
            onChange={handleChange}
            rows={4}
            className="w-full border rounded px-3 py-2 text-sm"
          />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">공연 시작</label>
            <input
              type="datetime-local"
              name="startDate"
              value={form.startDate}
              onChange={handleChange}
              className="w-full border rounded px-3 py-2 text-sm"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">공연 종료</label>
            <input
              type="datetime-local"
              name="endDate"
              value={form.endDate}
              onChange={handleChange}
              className="w-full border rounded px-3 py-2 text-sm"
              required
            />
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">예매 시작</label>
            <input
              type="datetime-local"
              name="bookingStartAt"
              value={form.bookingStartAt}
              onChange={handleChange}
              className="w-full border rounded px-3 py-2 text-sm"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">예매 종료</label>
            <input
              type="datetime-local"
              name="bookingEndAt"
              value={form.bookingEndAt}
              onChange={handleChange}
              className="w-full border rounded px-3 py-2 text-sm"
              required
            />
          </div>
        </div>
        <div className="flex gap-3 pt-4">
          <button
            type="submit"
            className="bg-blue-600 text-white px-6 py-2 rounded text-sm hover:bg-blue-700"
          >
            등록
          </button>
          <button
            type="button"
            onClick={() => navigate('/concerts')}
            className="border border-gray-300 px-6 py-2 rounded text-sm hover:bg-gray-50"
          >
            취소
          </button>
        </div>
      </form>
    </div>
  );
}
