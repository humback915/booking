import type { Seat } from '../types';

const STATUS_COLORS: Record<string, string> = {
  AVAILABLE: 'bg-green-400 hover:bg-green-500 cursor-pointer',
  LOCKED: 'bg-yellow-400 cursor-not-allowed',
  RESERVED: 'bg-orange-400 cursor-not-allowed',
  SOLD: 'bg-red-400 cursor-not-allowed',
  UNAVAILABLE: 'bg-gray-300 cursor-not-allowed',
};

interface SeatCellProps {
  seat: Seat;
  isSelected: boolean;
  onSelect: (seat: Seat) => void;
}

export function SeatCell({ seat, isSelected, onSelect }: SeatCellProps) {
  const colorClass = STATUS_COLORS[seat.seatStatus] || 'bg-gray-200';
  const selectedClass = isSelected ? 'ring-2 ring-blue-600 scale-110' : '';

  const handleClick = () => {
    if (seat.seatStatus === 'AVAILABLE') {
      onSelect(seat);
    }
  };

  return (
    <button
      onClick={handleClick}
      className={`w-8 h-8 rounded text-xs font-medium transition-all ${colorClass} ${selectedClass}`}
      title={`${seat.rowNum}행 ${seat.seatNum}번 (${seat.sectionLabel}) - ${seat.seatStatus}`}
    >
      {seat.seatNum}
    </button>
  );
}
