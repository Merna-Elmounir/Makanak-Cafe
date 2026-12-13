package com.makanak.person8;
import com.makanak.person8.model.Offer;
import com.makanak.person8.service.OfferService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OfferTest {

    public static void main(String[] args) {

        OfferService service = new OfferService();

        try {

            Offer offer = new Offer(
                    0,
                    "Weekend Discount",
                    "10% discount for weekend",
                    "percentage",
                    new BigDecimal("10"),
                    LocalDate.now(),
                    LocalDate.now().plusDays(7),
                    true
            );

            int generatedId = service.addOffer(offer);

            System.out.println("Offer added successfully!");
            System.out.println("Generated Offer ID: " + generatedId);

            System.out.println("\nAll Offers:");

            service.getAllOffers().forEach(item ->
                    System.out.println(
                            item.getOfferId() + " - "
                            + item.getOfferName() + " - "
                            + item.getDiscountValue()
                    )
            );

        } catch (Exception e) {
            System.out.println("Offer test failed!");
            e.printStackTrace();
        }
    }
}
