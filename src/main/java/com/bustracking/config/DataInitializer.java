package com.bustracking.config;

import com.bustracking.model.Bus;
import com.bustracking.model.Driver;
import com.bustracking.model.Notification;
import com.bustracking.model.Route;
import com.bustracking.repository.BusRepository;
import com.bustracking.repository.DriverRepository;
import com.bustracking.repository.NotificationRepository;
import com.bustracking.repository.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private BusRepository busRepository;
    
    @Autowired
    private DriverRepository driverRepository;
    
    @Autowired
    private RouteRepository routeRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Override
    public void run(String... args) throws Exception {
        Driver driver1 = new Driver(null, "John Smith", "+1-555-0101", "DL12345", 8);
        Driver driver2 = new Driver(null, "Sarah Johnson", "+1-555-0102", "DL12346", 5);
        Driver driver3 = new Driver(null, "Michael Brown", "+1-555-0103", "DL12347", 12);
        Driver driver4 = new Driver(null, "Emily Davis", "+1-555-0104", "DL12348", 6);
        Driver driver5 = new Driver(null, "David Wilson", "+1-555-0105", "DL12349", 10);
        
        driverRepository.saveAll(Arrays.asList(driver1, driver2, driver3, driver4, driver5));
        
        Route route1 = new Route(null, "Route A", "Main Campus", "North Campus", 
                Arrays.asList("Main Campus", "Library", "Student Center", "Engineering Building", "North Campus"), 
                15, 45);
        Route route2 = new Route(null, "Route B", "Main Campus", "Downtown", 
                Arrays.asList("Main Campus", "Medical Center", "City Hall", "Shopping District", "Downtown"), 
                20, 60);
        Route route3 = new Route(null, "Route C", "South Campus", "Main Campus", 
                Arrays.asList("South Campus", "Sports Complex", "Dormitories", "Cafeteria", "Main Campus"), 
                10, 30);
        
        routeRepository.saveAll(Arrays.asList(route1, route2, route3));
        
        Bus bus1 = new Bus(null, "BUS-101", "Route A", "On Time", 50, 32, 40.7128, -74.0060, "Library", 5, driver1, true);
        Bus bus2 = new Bus(null, "BUS-102", "Route B", "On Time", 45, 28, 40.7580, -73.9855, "Medical Center", 8, driver2, true);
        Bus bus3 = new Bus(null, "BUS-103", "Route A", "Delayed", 50, 45, 40.7489, -73.9680, "Engineering Building", 12, driver3, true);
        Bus bus4 = new Bus(null, "BUS-104", "Route C", "On Time", 40, 15, 40.7306, -73.9352, "Sports Complex", 3, driver4, true);
        Bus bus5 = new Bus(null, "BUS-105", "Route B", "On Time", 45, 38, 40.7614, -73.9776, "City Hall", 15, driver5, true);
        
        busRepository.saveAll(Arrays.asList(bus1, bus2, bus3, bus4, bus5));
        
        Notification notif1 = new Notification(null, "Bus Arriving Soon", 
                "BUS-101 will arrive at Library in 5 minutes", "info", false, null, bus1);
        Notification notif2 = new Notification(null, "Delay Alert", 
                "BUS-103 is running 10 minutes behind schedule", "warning", false, null, bus3);
        Notification notif3 = new Notification(null, "Route Update", 
                "Route B has been updated with new stops", "info", false, null, null);
        
        notificationRepository.saveAll(Arrays.asList(notif1, notif2, notif3));
        
        System.out.println("Sample data initialized successfully!");
    }
}
