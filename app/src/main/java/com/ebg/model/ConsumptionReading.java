package com.ebg.model;

import java.time.Instant;
import java.time.LocalDate;

public class ConsumptionReading {
    private Long id;
    private Long customerId;
    private LocalDate readingMonth; // first day of month
    private double kwh;
    private Long touWindowId; // nullable
    private Instant createdAt;

    public ConsumptionReading() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public LocalDate getReadingMonth() { return readingMonth; }
    public void setReadingMonth(LocalDate readingMonth) { this.readingMonth = readingMonth; }
    public double getKwh() { return kwh; }
    public void setKwh(double kwh) { this.kwh = kwh; }
    public Long getTouWindowId() { return touWindowId; }
    public void setTouWindowId(Long touWindowId) { this.touWindowId = touWindowId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}


