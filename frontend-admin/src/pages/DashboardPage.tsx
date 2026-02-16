export function DashboardPage() {
  return (
    <div>
      <h2 className="text-2xl font-bold mb-6">대시보드</h2>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white rounded-lg shadow p-6">
          <div className="text-sm text-gray-500">총 콘서트</div>
          <div className="text-3xl font-bold mt-2">-</div>
        </div>
        <div className="bg-white rounded-lg shadow p-6">
          <div className="text-sm text-gray-500">진행 중</div>
          <div className="text-3xl font-bold mt-2 text-blue-600">-</div>
        </div>
        <div className="bg-white rounded-lg shadow p-6">
          <div className="text-sm text-gray-500">총 예매</div>
          <div className="text-3xl font-bold mt-2 text-green-600">-</div>
        </div>
      </div>
    </div>
  );
}
