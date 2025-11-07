import { Bus, Notification, DashboardStats } from '@/types';

const API_BASE_URL = 'http://localhost:8080/api';

export const busApi = {
  getAllBuses: async (): Promise<Bus[]> => {
    const response = await fetch(`${API_BASE_URL}/buses`);
    return response.json();
  },

  getActiveBuses: async (): Promise<Bus[]> => {
    const response = await fetch(`${API_BASE_URL}/buses/active`);
    return response.json();
  },

  getBusById: async (id: number): Promise<Bus> => {
    const response = await fetch(`${API_BASE_URL}/buses/${id}`);
    return response.json();
  },

  createBus: async (bus: Partial<Bus>): Promise<Bus> => {
    const response = await fetch(`${API_BASE_URL}/buses`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(bus),
    });
    return response.json();
  },

  updateBus: async (id: number, bus: Partial<Bus>): Promise<Bus> => {
    const response = await fetch(`${API_BASE_URL}/buses/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(bus),
    });
    return response.json();
  },

  deleteBus: async (id: number): Promise<void> => {
    await fetch(`${API_BASE_URL}/buses/${id}`, {
      method: 'DELETE',
    });
  },

  stopBus: async (id: number): Promise<void> => {
    await fetch(`${API_BASE_URL}/buses/${id}/stop`, {
      method: 'POST',
    });
  },

  getDashboardStats: async (): Promise<DashboardStats> => {
    const response = await fetch(`${API_BASE_URL}/buses/stats`);
    return response.json();
  },
};

export const notificationApi = {
  getAllNotifications: async (): Promise<Notification[]> => {
    const response = await fetch(`${API_BASE_URL}/notifications`);
    return response.json();
  },

  getUnreadNotifications: async (): Promise<Notification[]> => {
    const response = await fetch(`${API_BASE_URL}/notifications/unread`);
    return response.json();
  },

  markAsRead: async (id: number): Promise<Notification> => {
    const response = await fetch(`${API_BASE_URL}/notifications/${id}/read`, {
      method: 'PUT',
    });
    return response.json();
  },

  markAllAsRead: async (): Promise<void> => {
    await fetch(`${API_BASE_URL}/notifications/read-all`, {
      method: 'PUT',
    });
  },
};
