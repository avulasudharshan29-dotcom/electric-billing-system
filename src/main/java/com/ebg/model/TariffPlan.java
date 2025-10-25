package com.ebg.model;

import java.time.LocalDate;

public class TariffPlan {
    private Long id;
    private String name;
    private String description;
    private String currency;
    private double fixedCharge;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo; // nullable
    private boolean tou;

    public TariffPlan() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public double getFixedCharge() { return fixedCharge; }
    public void setFixedCharge(double fixedCharge) { this.fixedCharge = fixedCharge; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
    public boolean isTou() { return tou; }
    public void setTou(boolean tou) { this.tou = tou; }
}


