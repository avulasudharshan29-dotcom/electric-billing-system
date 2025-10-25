package com.ebg.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model class representing billing information for payment processing.
 * Contains bill details, customer information, and payment data.
 */
public class BillingInfo {
    
    public enum PaymentMethod {
        QR_CODE("QR Code"),
        CARD("Card Payment");
        
        private final String displayName;
        
        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private String meterId;
    private String customerName;
    private double unitsConsumed;
    private BigDecimal totalAmount;
    private LocalDateTime billingDate;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private boolean isPaid;
    private LocalDateTime paymentDate;
    
    // Default constructor
    public BillingInfo() {
        this.billingDate = LocalDateTime.now();
        this.isPaid = false;
    }
    
    // Constructor with essential fields
    public BillingInfo(String meterId, String customerName, double unitsConsumed, 
                      BigDecimal totalAmount) {
        this();
        this.meterId = meterId;
        this.customerName = customerName;
        this.unitsConsumed = unitsConsumed;
        this.totalAmount = totalAmount;
    }
    
    // Getters and Setters
    public String getMeterId() {
        return meterId;
    }
    
    public void setMeterId(String meterId) {
        this.meterId = meterId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public double getUnitsConsumed() {
        return unitsConsumed;
    }
    
    public void setUnitsConsumed(double unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public LocalDateTime getBillingDate() {
        return billingDate;
    }
    
    public void setBillingDate(LocalDateTime billingDate) {
        this.billingDate = billingDate;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public boolean isPaid() {
        return isPaid;
    }
    
    public void setPaid(boolean paid) {
        isPaid = paid;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    /**
     * Generates a unique transaction ID for this billing info.
     */
    public void generateTransactionId() {
        this.transactionId = String.format("TXN_%s_%d", 
            meterId, 
            System.currentTimeMillis() % 100000);
    }
    
    /**
     * Marks the bill as paid with the specified payment method.
     */
    public void markAsPaid(PaymentMethod method) {
        this.paymentMethod = method;
        this.isPaid = true;
        this.paymentDate = LocalDateTime.now();
        if (this.transactionId == null) {
            generateTransactionId();
        }
    }
    
    /**
     * Gets formatted billing summary for display.
     */
    public String getBillingSummary() {
        return String.format(
            "Bill Summary:\n" +
            "Customer: %s\n" +
            "Meter ID: %s\n" +
            "Units: %.2f kWh\n" +
            "Amount: $%.2f\n" +
            "Date: %s",
            customerName, meterId, unitsConsumed, 
            totalAmount.doubleValue(),
            billingDate.toString().substring(0, 19)
        );
    }
    
    /**
     * Gets QR code data for payment processing.
     */
    public String getQRCodeData() {
        return String.format(
            "BILL_PAYMENT|%s|%s|%.2f|%s",
            meterId,
            customerName,
            totalAmount.doubleValue(),
            billingDate.toString()
        );
    }
    
    @Override
    public String toString() {
        return String.format("BillingInfo{meterId='%s', customer='%s', amount=%.2f, paid=%s}", 
                meterId, customerName, totalAmount.doubleValue(), isPaid);
    }
}
