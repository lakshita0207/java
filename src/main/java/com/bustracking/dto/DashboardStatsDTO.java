package com.bustracking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private Integer totalBuses;
    private Integer activeBuses;
    private Integer delayedBuses;
    private Integer totalCapacity;
    private Integer availableSeats;
    private Integer nextArrivalMinutes;
    private String nextArrivalBus;
}
