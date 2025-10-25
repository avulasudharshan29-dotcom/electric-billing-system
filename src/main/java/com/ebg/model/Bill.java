package com.ebg.model;

import java.time.Instant;
import java.time.LocalDate;

public class Bill {
    public enum Status { DRAFT, ISSUED, PAID, OVERDUE }

    private Long id;
    private Long customerId;
    private LocalDate billingMonth;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private Long tariffPlanId;
    private double totalKwh;
    private double amountDue;
    private Double co2Kg;
    private Status status;
    private Instant createdAt;

    public Bill() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public LocalDate getBillingMonth() { return billingMonth; }
    public void setBillingMonth(LocalDate billingMonth) { this.billingMonth = billingMonth; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Long getTariffPlanId() { return tariffPlanId; }
    public void setTariffPlanId(Long tariffPlanId) { this.tariffPlanId = tariffPlanId; }
    public double getTotalKwh() { return totalKwh; }
    public void setTotalKwh(double totalKwh) { this.totalKwh = totalKwh; }
    public double getAmountDue() { return amountDue; }
    public void setAmountDue(double amountDue) { this.amountDue = amountDue; }
    public Double getCo2Kg() { return co2Kg; }
    public void setCo2Kg(Double co2Kg) { this.co2Kg = co2Kg; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}


