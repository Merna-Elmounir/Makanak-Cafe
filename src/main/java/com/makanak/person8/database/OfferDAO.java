
package com.makanak.person8.database;

import com.makanak.person8.model.Offer;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OfferDAO {

    // Add a new offer
    public int addOffer(Offer offer) throws SQLException {

        String sql = """
                INSERT INTO offers
                (offer_name, description, discount_type,
                 discount_value, start_date, end_date, is_active)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, offer.getOfferName());
            statement.setString(2, offer.getDescription());
            statement.setString(3, offer.getDiscountType());
            statement.setBigDecimal(4, offer.getDiscountValue());
            statement.setDate(5,
                    java.sql.Date.valueOf(offer.getStartDate()));
            statement.setDate(6,
                    java.sql.Date.valueOf(offer.getEndDate()));
            statement.setBoolean(7, offer.isActive());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        return -1;
    }

    // Get all offers
    public List<Offer> getAllOffers() throws SQLException {

        List<Offer> offers = new ArrayList<>();

        String sql = "SELECT * FROM offers ORDER BY offer_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Offer offer = new Offer(
                        result.getInt("offer_id"),
                        result.getString("offer_name"),
                        result.getString("description"),
                        result.getString("discount_type"),
                        result.getBigDecimal("discount_value"),
                        result.getDate("start_date").toLocalDate(),
                        result.getDate("end_date").toLocalDate(),
                        result.getBoolean("is_active")
                );

                offers.add(offer);
            }
        }

        return offers;
    }

    // Update an existing offer
    public boolean updateOffer(Offer offer) throws SQLException {

        String sql = """
                UPDATE offers
                SET offer_name = ?,
                    description = ?,
                    discount_type = ?,
                    discount_value = ?,
                    start_date = ?,
                    end_date = ?,
                    is_active = ?
                WHERE offer_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, offer.getOfferName());
            statement.setString(2, offer.getDescription());
            statement.setString(3, offer.getDiscountType());
            statement.setBigDecimal(4, offer.getDiscountValue());
            statement.setDate(5,
                    java.sql.Date.valueOf(offer.getStartDate()));
            statement.setDate(6,
                    java.sql.Date.valueOf(offer.getEndDate()));
            statement.setBoolean(7, offer.isActive());
            statement.setInt(8, offer.getOfferId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete an offer
    public boolean deleteOffer(int offerId) throws SQLException {

        String sql = "DELETE FROM offers WHERE offer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, offerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Activate or deactivate an offer
    public boolean updateOfferStatus(
            int offerId, boolean active) throws SQLException {

        String sql = """
                UPDATE offers
                SET is_active = ?
                WHERE offer_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, active);
            statement.setInt(2, offerId);

            return statement.executeUpdate() > 0;
        }
    }
}
