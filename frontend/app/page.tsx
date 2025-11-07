"use client";

import { useEffect, useState } from 'react';
import { Bus, Notification, DashboardStats } from '@/types';
import { busApi, notificationApi } from '@/services/api';
import { websocketService } from '@/services/websocket';
import BusCard from '@/components/BusCard';
import StatsCard from '@/components/StatsCard';
import NotificationPanel from '@/components/NotificationPanel';

export default function Home() {
  const [viewMode, setViewMode] = useState<'student' | 'admin'>('student');
  const [buses, setBuses] = useState<Bus[]>([]);
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
    
    websocketService.connect(
      (updatedBus: Bus) => {
        setBuses(prevBuses => {
          const index = prevBuses.findIndex(b => b.id === updatedBus.id);
          if (index !== -1) {
            const newBuses = [...prevBuses];
            newBuses[index] = updatedBus;
            return newBuses;
          }
          return prevBuses;
        });
        loadStats();
      },
      (newNotification: Notification) => {
        setNotifications(prev => [newNotification, ...prev]);
      }
    );

    const interval = setInterval(loadStats, 10000);

    return () => {
      websocketService.disconnect();
      clearInterval(interval);
    };
  }, []);

  const loadData = async () => {
    try {
      const [busesData, notificationsData, statsData] = await Promise.all([
        busApi.getActiveBuses(),
        notificationApi.getAllNotifications(),
        busApi.getDashboardStats(),
      ]);
      setBuses(busesData);
      setNotifications(notificationsData);
      setStats(statsData);
    } catch (error) {
      console.error('Error loading data:', error);
    } finally {
      setLoading(false);
    }
  };

  const loadStats = async () => {
    try {
      const statsData = await busApi.getDashboardStats();
      setStats(statsData);
    } catch (error) {
      console.error('Error loading stats:', error);
    }
  };

  const handleStopBus = async (id: number) => {
    try {
      await busApi.stopBus(id);
      await loadData();
    } catch (error) {
      console.error('Error stopping bus:', error);
    }
  };

  const handleMarkAsRead = async (id: number) => {
    try {
      await notificationApi.markAsRead(id);
      setNotifications(prev =>
        prev.map(n => (n.id === id ? { ...n, isRead: true } : n))
      );
    } catch (error) {
      console.error('Error marking notification as read:', error);
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
    } catch (error) {
      console.error('Error marking all notifications as read:', error);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex justify-between items-center">
            <h1 className="text-3xl font-bold text-gray-900">Bus Tracking System</h1>
            <div className="flex gap-2">
              <button
                onClick={() => setViewMode('student')}
                className={`px-4 py-2 rounded-lg font-semibold transition-colors ${
                  viewMode === 'student'
                    ? 'bg-blue-600 text-white'
                    : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
                }`}
              >
                Student View
              </button>
              <button
                onClick={() => setViewMode('admin')}
                className={`px-4 py-2 rounded-lg font-semibold transition-colors ${
                  viewMode === 'admin'
                    ? 'bg-blue-600 text-white'
                    : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
                }`}
              >
                Admin View
              </button>
            </div>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {viewMode === 'student' ? (
          <>
            <h2 className="text-2xl font-bold text-gray-800 mb-6">Student Dashboard</h2>
            
            {stats && (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                <StatsCard
                  title="Active Buses"
                  value={stats.activeBuses}
                  subtitle={`${stats.totalBuses} total`}
                  color="blue"
                />
                <StatsCard
                  title="Available Seats"
                  value={stats.availableSeats}
                  subtitle={`${stats.totalCapacity} total capacity`}
                  color="green"
                />
                <StatsCard
                  title="Next Arrival"
                  value={`${stats.nextArrivalMinutes || 0} min`}
                  subtitle={stats.nextArrivalBus || 'No buses'}
                  color="purple"
                />
                <StatsCard
                  title="Delayed Buses"
                  value={stats.delayedBuses}
                  color="orange"
                />
              </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2">
                <h3 className="text-xl font-bold text-gray-800 mb-4">Live Bus Tracking</h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {buses.map(bus => (
                    <BusCard key={bus.id} bus={bus} />
                  ))}
                </div>
              </div>

              <div>
                <NotificationPanel
                  notifications={notifications}
                  onMarkAsRead={handleMarkAsRead}
                  onMarkAllAsRead={handleMarkAllAsRead}
                />
              </div>
            </div>
          </>
        ) : (
          <>
            <h2 className="text-2xl font-bold text-gray-800 mb-6">Admin Dashboard</h2>
            
            {stats && (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                <StatsCard
                  title="Total Buses"
                  value={stats.totalBuses}
                  color="blue"
                />
                <StatsCard
                  title="Active Buses"
                  value={stats.activeBuses}
                  subtitle={`${stats.totalBuses - stats.activeBuses} stopped`}
                  color="green"
                />
                <StatsCard
                  title="Delayed Buses"
                  value={stats.delayedBuses}
                  color="orange"
                />
                <StatsCard
                  title="Total Capacity"
                  value={stats.totalCapacity}
                  subtitle={`${stats.availableSeats} available`}
                  color="purple"
                />
              </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2">
                <h3 className="text-xl font-bold text-gray-800 mb-4">Fleet Management</h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {buses.map(bus => (
                    <BusCard
                      key={bus.id}
                      bus={bus}
                      onStop={handleStopBus}
                      isAdmin={true}
                    />
                  ))}
                </div>
              </div>

              <div>
                <NotificationPanel
                  notifications={notifications}
                  onMarkAsRead={handleMarkAsRead}
                  onMarkAllAsRead={handleMarkAllAsRead}
                />
              </div>
            </div>
          </>
        )}
      </main>
    </div>
  );
}
