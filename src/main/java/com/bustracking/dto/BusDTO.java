package com.bustracking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusDTO {
    private Long id;
    private String busNumber;
    private String routeName;
    private String status;
    private Integer totalSeats;
    private Integer occupiedSeats;
    private Integer availableSeats;
    private Double occupancyPercentage;
    private Double currentLatitude;
    private Double currentLongitude;
    private String nextStop;
    private Integer etaMinutes;
    private DriverDTO driver;
    private Boolean isActive;
}
