package com.ebg.model;

import java.time.LocalTime;

public class TOUWindow {
    private Long id;
    private Long tariffPlanId;
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;
    private double rateMultiplier;

    public TOUWindow() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTariffPlanId() { return tariffPlanId; }
    public void setTariffPlanId(Long tariffPlanId) { this.tariffPlanId = tariffPlanId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public double getRateMultiplier() { return rateMultiplier; }
    public void setRateMultiplier(double rateMultiplier) { this.rateMultiplier = rateMultiplier; }
}


