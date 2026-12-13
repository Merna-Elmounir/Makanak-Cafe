
package com.makanak.person8.service;

import com.makanak.person8.database.OfferDAO;
import com.makanak.person8.model.Offer;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OfferService {

    private final OfferDAO offerDAO = new OfferDAO();

    // Add new offer
    public int addOffer(Offer offer) throws SQLException {

        validateOffer(offer);

        return offerDAO.addOffer(offer);
    }

    // Update existing offer
    public boolean updateOffer(Offer offer) throws SQLException {

        validateOffer(offer);

        return offerDAO.updateOffer(offer);
    }

    // Delete offer
    public boolean deleteOffer(int offerId) throws SQLException {

        return offerDAO.deleteOffer(offerId);
    }

    // Get all offers
    public List<Offer> getAllOffers() throws SQLException {

        return offerDAO.getAllOffers();
    }

    // Activate or deactivate offer
    public boolean updateOfferStatus(
            int offerId, boolean active) throws SQLException {

        return offerDAO.updateOfferStatus(offerId, active);
    }

    // Check if offer is currently valid
    public boolean isOfferValid(Offer offer) {

        if (offer == null || !offer.isActive()
                || offer.getStartDate() == null
                || offer.getEndDate() == null) {
            return false;
        }

        LocalDate today = LocalDate.now();

        return !today.isBefore(offer.getStartDate())
                && !today.isAfter(offer.getEndDate());
    }

    // Calculate discounted price
    public BigDecimal calculateDiscountedPrice(
            BigDecimal originalPrice, Offer offer) {

        if (originalPrice == null || originalPrice.signum() < 0) {
            throw new IllegalArgumentException("Invalid original price");
        }

        if (!isOfferValid(offer)) {
            return originalPrice;
        }

        BigDecimal discount;

        if ("percentage".equalsIgnoreCase(offer.getDiscountType())) {

            discount = originalPrice
                    .multiply(offer.getDiscountValue())
                    .divide(new BigDecimal("100"));

        } else {

            discount = offer.getDiscountValue();
        }

        return originalPrice.subtract(discount)
                .max(BigDecimal.ZERO);
    }

    // Validate offer data
    private void validateOffer(Offer offer) {

        if (offer == null) {
            throw new IllegalArgumentException("Offer cannot be null");
        }

        if (offer.getOfferName() == null
                || offer.getOfferName().isBlank()) {
            throw new IllegalArgumentException("Offer name is required");
        }

        if (offer.getDiscountType() == null
                || (!offer.getDiscountType().equalsIgnoreCase("percentage")
                && !offer.getDiscountType().equalsIgnoreCase("fixed"))) {
            throw new IllegalArgumentException("Invalid discount type");
        }

        if (offer.getDiscountValue() == null
                || offer.getDiscountValue().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Discount value must be positive");
        }

        if ("percentage".equalsIgnoreCase(offer.getDiscountType())
                && offer.getDiscountValue().compareTo(
                        new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100");
        }

        if (offer.getStartDate() == null
                || offer.getEndDate() == null) {
            throw new IllegalArgumentException("Offer dates are required");
        }

        if (offer.getEndDate().isBefore(offer.getStartDate())) {
            throw new IllegalArgumentException(
                    "Invalid offer date range");
        }
    }
}

