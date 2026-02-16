import { useMemo } from 'react';
import type { Seat } from '../types';
import { SeatCell } from './SeatCell';

interface SeatGridProps {
  seats: Seat[];
  selectedSeatId: number | null;
  onSelect: (seat: Seat) => void;
}

export function SeatGrid({ seats, selectedSeatId, onSelect }: SeatGridProps) {
  const groupedByRow = useMemo(() => {
    const map = new Map<number, Seat[]>();
    const sorted = [...seats].sort((a, b) =>
      a.rowNum !== b.rowNum ? a.rowNum - b.rowNum : a.seatNum - b.seatNum
    );
    for (const seat of sorted) {
      const row = map.get(seat.rowNum) || [];
      row.push(seat);
      map.set(seat.rowNum, row);
    }
    return map;
  }, [seats]);

  return (
    <div className="space-y-2">
      {/* 스테이지 */}
      <div className="bg-gray-700 text-white text-center py-2 rounded-lg mb-6 text-sm font-semibold">
        STAGE
      </div>

      {/* 좌석 그리드 */}
      {Array.from(groupedByRow.entries()).map(([rowNum, rowSeats]) => (
        <div key={rowNum} className="flex items-center gap-1">
          <span className="w-8 text-xs text-gray-500 text-right pr-1">
            {rowNum}
          </span>
          <div className="flex gap-1 flex-wrap">
            {rowSeats.map((seat) => (
              <SeatCell
                key={seat.id}
                seat={seat}
                isSelected={seat.id === selectedSeatId}
                onSelect={onSelect}
              />
            ))}
          </div>
        </div>
      ))}

      {/* 범례 */}
      <div className="flex gap-4 mt-6 justify-center text-xs">
        <span className="flex items-center gap-1">
          <span className="w-4 h-4 bg-green-400 rounded inline-block" /> 선택가능
        </span>
        <span className="flex items-center gap-1">
          <span className="w-4 h-4 bg-yellow-400 rounded inline-block" /> 선택중
        </span>
        <span className="flex items-center gap-1">
          <span className="w-4 h-4 bg-red-400 rounded inline-block" /> 판매완료
        </span>
        <span className="flex items-center gap-1">
          <span className="w-4 h-4 bg-gray-300 rounded inline-block" /> 불가
        </span>
      </div>
    </div>
  );
}
