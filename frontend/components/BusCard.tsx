"use client";

import { Bus } from '@/types';

interface BusCardProps {
  bus: Bus;
  onStop?: (id: number) => void;
  isAdmin?: boolean;
}

export default function BusCard({ bus, onStop, isAdmin = false }: BusCardProps) {
  const statusColor = bus.status === 'On Time' ? 'bg-green-500' : 'bg-orange-500';
  const occupancyColor = bus.occupancyPercentage > 80 ? 'bg-red-500' : 
                         bus.occupancyPercentage > 50 ? 'bg-yellow-500' : 'bg-green-500';

  return (
    <div className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
      <div className="flex justify-between items-start mb-4">
        <div>
          <h3 className="text-xl font-bold text-gray-800">{bus.busNumber}</h3>
          <p className="text-gray-600">{bus.routeName}</p>
        </div>
        <span className={`${statusColor} text-white px-3 py-1 rounded-full text-sm font-semibold`}>
          {bus.status}
        </span>
      </div>

      <div className="space-y-3">
        <div>
          <div className="flex justify-between text-sm mb-1">
            <span className="text-gray-600">Capacity</span>
            <span className="font-semibold text-gray-800">
              {bus.occupiedSeats}/{bus.totalSeats} seats
            </span>
          </div>
          <div className="w-full bg-gray-200 rounded-full h-2">
            <div 
              className={`${occupancyColor} h-2 rounded-full transition-all`}
              style={{ width: `${bus.occupancyPercentage}%` }}
            />
          </div>
        </div>

        <div className="flex justify-between items-center">
          <div>
            <p className="text-sm text-gray-600">Next Stop</p>
            <p className="font-semibold text-gray-800">{bus.nextStop}</p>
          </div>
          <div className="text-right">
            <p className="text-sm text-gray-600">ETA</p>
            <p className="font-bold text-blue-600">{bus.etaMinutes} min</p>
          </div>
        </div>

        {isAdmin && bus.driver && (
          <div className="pt-3 border-t border-gray-200">
            <p className="text-sm text-gray-600">Driver</p>
            <p className="font-semibold text-gray-800">{bus.driver.name}</p>
            <p className="text-xs text-gray-500">{bus.driver.phoneNumber}</p>
          </div>
        )}

        {isAdmin && onStop && bus.isActive && (
          <button
            onClick={() => onStop(bus.id)}
            className="w-full mt-3 bg-red-500 hover:bg-red-600 text-white font-semibold py-2 px-4 rounded transition-colors"
          >
            Stop Bus
          </button>
        )}
      </div>
    </div>
  );
}
