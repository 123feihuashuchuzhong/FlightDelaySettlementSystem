package com.airport.flightdelay.model.query;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DelayDataQuery {
    private String flightNumber;
    private String airline;
    private String delayReason;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
}