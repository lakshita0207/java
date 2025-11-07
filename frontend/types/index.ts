export interface Driver {
  id: number;
  name: string;
  phoneNumber: string;
  licenseNumber: string;
  experienceYears: number;
}

export interface Bus {
  id: number;
  busNumber: string;
  routeName: string;
  status: string;
  totalSeats: number;
  occupiedSeats: number;
  availableSeats: number;
  occupancyPercentage: number;
  currentLatitude: number;
  currentLongitude: number;
  nextStop: string;
  etaMinutes: number;
  driver: Driver;
  isActive: boolean;
}

export interface Notification {
  id: number;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt: string;
  bus?: Bus;
}

export interface DashboardStats {
  totalBuses: number;
  activeBuses: number;
  delayedBuses: number;
  totalCapacity: number;
  availableSeats: number;
  nextArrivalMinutes: number;
  nextArrivalBus: string;
}
