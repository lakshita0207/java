package com.bustracking.service;

import com.bustracking.dto.BusDTO;
import com.bustracking.dto.DashboardStatsDTO;
import com.bustracking.dto.DriverDTO;
import com.bustracking.model.Bus;
import com.bustracking.model.Driver;
import com.bustracking.model.Notification;
import com.bustracking.repository.BusRepository;
import com.bustracking.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class BusService {
    
    @Autowired
    private BusRepository busRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    private Random random = new Random();
    
    public List<BusDTO> getAllBuses() {
        return busRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BusDTO> getActiveBuses() {
        return busRepository.findByIsActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public BusDTO getBusById(Long id) {
        return busRepository.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }
    
    public BusDTO createBus(Bus bus) {
        bus.setIsActive(true);
        Bus savedBus = busRepository.save(bus);
        return convertToDTO(savedBus);
    }
    
    public BusDTO updateBus(Long id, Bus busDetails) {
        return busRepository.findById(id)
                .map(bus -> {
                    bus.setBusNumber(busDetails.getBusNumber());
                    bus.setRouteName(busDetails.getRouteName());
                    bus.setStatus(busDetails.getStatus());
                    bus.setTotalSeats(busDetails.getTotalSeats());
                    bus.setOccupiedSeats(busDetails.getOccupiedSeats());
                    bus.setCurrentLatitude(busDetails.getCurrentLatitude());
                    bus.setCurrentLongitude(busDetails.getCurrentLongitude());
                    bus.setNextStop(busDetails.getNextStop());
                    bus.setEtaMinutes(busDetails.getEtaMinutes());
                    bus.setDriver(busDetails.getDriver());
                    bus.setIsActive(busDetails.getIsActive());
                    return convertToDTO(busRepository.save(bus));
                })
                .orElse(null);
    }
    
    public void deleteBus(Long id) {
        busRepository.deleteById(id);
    }
    
    public void stopBus(Long id) {
        busRepository.findById(id).ifPresent(bus -> {
            bus.setIsActive(false);
            bus.setStatus("Stopped");
            busRepository.save(bus);
            
            Notification notification = new Notification();
            notification.setTitle("Bus Stopped");
            notification.setMessage("Bus " + bus.getBusNumber() + " has been stopped");
            notification.setType("warning");
            notification.setBus(bus);
            notificationRepository.save(notification);
            
            messagingTemplate.convertAndSend("/topic/buses", convertToDTO(bus));
            messagingTemplate.convertAndSend("/topic/notifications", notification);
        });
    }
    
    public DashboardStatsDTO getDashboardStats() {
        List<Bus> allBuses = busRepository.findAll();
        List<Bus> activeBuses = busRepository.findByIsActiveTrue();
        List<Bus> delayedBuses = busRepository.findByStatus("Delayed");
        
        int totalCapacity = activeBuses.stream()
                .mapToInt(Bus::getTotalSeats)
                .sum();
        
        int availableSeats = activeBuses.stream()
                .mapToInt(Bus::getAvailableSeats)
                .sum();
        
        Bus nextBus = activeBuses.stream()
                .filter(bus -> bus.getEtaMinutes() != null)
                .min(Comparator.comparing(Bus::getEtaMinutes))
                .orElse(null);
        
        DashboardStatsDTO stats = new DashboardStatsDTO();
        stats.setTotalBuses(allBuses.size());
        stats.setActiveBuses(activeBuses.size());
        stats.setDelayedBuses(delayedBuses.size());
        stats.setTotalCapacity(totalCapacity);
        stats.setAvailableSeats(availableSeats);
        
        if (nextBus != null) {
            stats.setNextArrivalMinutes(nextBus.getEtaMinutes());
            stats.setNextArrivalBus(nextBus.getBusNumber());
        }
        
        return stats;
    }
    
    @Scheduled(fixedRate = 5000)
    public void updateBusLocations() {
        List<Bus> activeBuses = busRepository.findByIsActiveTrue();
        
        for (Bus bus : activeBuses) {
            bus.setCurrentLatitude(bus.getCurrentLatitude() + (random.nextDouble() - 0.5) * 0.001);
            bus.setCurrentLongitude(bus.getCurrentLongitude() + (random.nextDouble() - 0.5) * 0.001);
            
            if (bus.getEtaMinutes() != null && bus.getEtaMinutes() > 0) {
                bus.setEtaMinutes(bus.getEtaMinutes() - 1);
                
                if (bus.getEtaMinutes() == 2) {
                    Notification notification = new Notification();
                    notification.setTitle("Bus Arriving Soon");
                    notification.setMessage("Bus " + bus.getBusNumber() + " will arrive at " + bus.getNextStop() + " in 2 minutes");
                    notification.setType("info");
                    notification.setBus(bus);
                    notificationRepository.save(notification);
                    messagingTemplate.convertAndSend("/topic/notifications", notification);
                }
            }
            
            if (random.nextInt(100) < 5) {
                int change = random.nextInt(5) - 2;
                int newOccupancy = Math.max(0, Math.min(bus.getTotalSeats(), bus.getOccupiedSeats() + change));
                bus.setOccupiedSeats(newOccupancy);
            }
            
            busRepository.save(bus);
            messagingTemplate.convertAndSend("/topic/buses", convertToDTO(bus));
        }
    }
    
    private BusDTO convertToDTO(Bus bus) {
        BusDTO dto = new BusDTO();
        dto.setId(bus.getId());
        dto.setBusNumber(bus.getBusNumber());
        dto.setRouteName(bus.getRouteName());
        dto.setStatus(bus.getStatus());
        dto.setTotalSeats(bus.getTotalSeats());
        dto.setOccupiedSeats(bus.getOccupiedSeats());
        dto.setAvailableSeats(bus.getAvailableSeats());
        dto.setOccupancyPercentage(bus.getOccupancyPercentage());
        dto.setCurrentLatitude(bus.getCurrentLatitude());
        dto.setCurrentLongitude(bus.getCurrentLongitude());
        dto.setNextStop(bus.getNextStop());
        dto.setEtaMinutes(bus.getEtaMinutes());
        dto.setIsActive(bus.getIsActive());
        
        if (bus.getDriver() != null) {
            dto.setDriver(convertDriverToDTO(bus.getDriver()));
        }
        
        return dto;
    }
    
    private DriverDTO convertDriverToDTO(Driver driver) {
        DriverDTO dto = new DriverDTO();
        dto.setId(driver.getId());
        dto.setName(driver.getName());
        dto.setPhoneNumber(driver.getPhoneNumber());
        dto.setLicenseNumber(driver.getLicenseNumber());
        dto.setExperienceYears(driver.getExperienceYears());
        return dto;
    }
}
