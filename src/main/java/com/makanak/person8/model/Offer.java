
package com.makanak.person8.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Offer {

    private int offerId;
    private String offerName;
    private String description;
    private String discountType;
    private BigDecimal discountValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;

    // Constructor
    public Offer(int offerId, String offerName, String description,
                 String discountType, BigDecimal discountValue,
                 LocalDate startDate, LocalDate endDate,
                 boolean active) {

        this.offerId = offerId;
        this.offerName = offerName;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
    }

    // Getters
    public int getOfferId() {
        return offerId;
    }

    public String getOfferName() {
        return offerName;
    }

    public String getDescription() {
        return description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    // Setters
    public void setOfferName(String offerName) {
        this.offerName = offerName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Calculate Offer Status
    public String getOfferStatus() {

        if (!active) {
            return "Inactive";
        }

        LocalDate today = LocalDate.now();

        if (today.isBefore(startDate)) {
            return "Scheduled";
        }

        if (today.isAfter(endDate)) {
            return "Expired";
        }

        return "Active";
    }
}
