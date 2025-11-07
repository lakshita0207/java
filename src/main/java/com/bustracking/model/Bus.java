package com.bustracking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "buses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String busNumber;
    private String routeName;
    private String status;
    private Integer totalSeats;
    private Integer occupiedSeats;
    private Double currentLatitude;
    private Double currentLongitude;
    private String nextStop;
    private Integer etaMinutes;
    
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private Driver driver;
    
    private Boolean isActive;
    
    public Integer getAvailableSeats() {
        return totalSeats - occupiedSeats;
    }
    
    public Double getOccupancyPercentage() {
        return (occupiedSeats.doubleValue() / totalSeats.doubleValue()) * 100;
    }
}
