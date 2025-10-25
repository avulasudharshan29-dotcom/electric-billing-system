package com.ebg.model;

public class TariffSlab {
    private Long id;
    private Long tariffPlanId;
    private double minKwh;
    private Double maxKwh; // nullable
    private double ratePerKwh;
    private int sortOrder;

    public TariffSlab() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTariffPlanId() { return tariffPlanId; }
    public void setTariffPlanId(Long tariffPlanId) { this.tariffPlanId = tariffPlanId; }
    public double getMinKwh() { return minKwh; }
    public void setMinKwh(double minKwh) { this.minKwh = minKwh; }
    public Double getMaxKwh() { return maxKwh; }
    public void setMaxKwh(Double maxKwh) { this.maxKwh = maxKwh; }
    public double getRatePerKwh() { return ratePerKwh; }
    public void setRatePerKwh(double ratePerKwh) { this.ratePerKwh = ratePerKwh; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}


