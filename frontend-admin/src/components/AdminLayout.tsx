import { Link, Outlet } from 'react-router-dom';

export function AdminLayout() {
  return (
    <div className="min-h-screen bg-gray-100 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-gray-900 text-white">
        <div className="p-4 border-b border-gray-700">
          <h1 className="text-lg font-bold">Admin Dashboard</h1>
        </div>
        <nav className="p-4 space-y-2">
          <Link
            to="/dashboard"
            className="block px-3 py-2 rounded hover:bg-gray-700 text-sm"
          >
            대시보드
          </Link>
          <Link
            to="/concerts"
            className="block px-3 py-2 rounded hover:bg-gray-700 text-sm"
          >
            콘서트 관리
          </Link>
          <Link
            to="/concerts/new"
            className="block px-3 py-2 rounded hover:bg-gray-700 text-sm"
          >
            콘서트 등록
          </Link>
        </nav>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-8">
        <Outlet />
      </main>
    </div>
  );
}
