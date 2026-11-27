package com.rbdip.bookstore.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingCalculatorTest {

    private final PricingCalculator calculator =
            new PricingCalculator();

    private PricingCalculator.LineItem item(
            String price, int quantity) {

        return new PricingCalculator.LineItem(
                new BigDecimal(price), quantity);
    }

    private void assertTotal(
            String expected,
            List<PricingCalculator.LineItem> items,
            String customerType,
            String couponCode) {

        assertEquals(
                new BigDecimal(expected),
                calculator.calculateOrderTotal(
                        items, customerType, couponCode));
    }

    @Test
    void calculatesRegularOrder() {
        assertTotal("20.00",
                List.of(item("10.00", 2)),
                "regular", null);
    }

    @Test
    void calculatesMultipleItems() {
        assertTotal("35.00",
                List.of(item("10.00", 2),
                        item("5.00", 3)),
                "regular", null);
    }

    @Test
    void appliesVipDiscount() {
        assertTotal("90.00",
                List.of(item("100.00", 1)),
                "vip", null);
    }

    @Test
    void appliesWholesaleDiscount() {
        assertTotal("85.00",
                List.of(item("100.00", 1)),
                "wholesale", null);
    }

    @Test
    void appliesFixedCoupon() {
        assertTotal("90.00",
                List.of(item("100.00", 1)),
                "regular", "SAVE10");
    }

    @Test
    void appliesPercentageCoupon() {
        assertTotal("80.00",
                List.of(item("100.00", 1)),
                "regular", "SAVE20PERCENT");
    }

    @Test
    void ignoresUnknownCoupon() {
        assertTotal("100.00",
                List.of(item("100.00", 1)),
                "regular", "UNKNOWN");
    }

    @Test
    void handlesNullCustomerType() {
        assertTotal("100.00",
                List.of(item("100.00", 1)),
                null, null);
    }

    @Test
    void doesNotApplyBulkDiscountBelowBoundary() {
        assertTotal("90.00",
                List.of(item("10.00", 9)),
                "regular", null);
    }

    @Test
    void doesNotApplyBulkDiscountAtBoundary() {
        assertTotal("100.00",
                List.of(item("10.00", 10)),
                "regular", null);
    }

    @Test
    void appliesBulkDiscountAboveBoundary() {
        assertTotal("104.50",
                List.of(item("10.00", 11)),
                "regular", null);
    }

    @Test
    void doesNotApplyLargeDiscountBelowBoundary() {
        assertTotal("999.00",
                List.of(item("999.00", 1)),
                "regular", null);
    }

    @Test
    void doesNotApplyLargeDiscountAtBoundary() {
        assertTotal("1000.00",
                List.of(item("1000.00", 1)),
                "regular", null);
    }

    @Test
    void appliesLargeDiscountAboveBoundary() {
        assertTotal("980.98",
                List.of(item("1001.00", 1)),
                "regular", null);
    }

    @Test
    void preventsNegativeTotal() {
        assertTotal("0.00",
                List.of(item("5.00", 1)),
                "regular", "SAVE10");
    }

    @Test
    void handlesEmptyOrder() {
        assertTotal("0.00",
                List.of(),
                "regular", null);
    }

    @Test
    void roundsTotalToTwoDecimalPlaces() {
        assertTotal("10.01",
                List.of(item("10.005", 1)),
                "regular", null);
    }

    @Test
    void combinesVipAndPercentageCoupon() {
        assertTotal("72.00",
                List.of(item("100.00", 1)),
                "vip", "SAVE20PERCENT");
    }

    @Test
    void combinesVipAndFixedCoupon() {
        assertTotal("80.00",
                List.of(item("100.00", 1)),
                "vip", "SAVE10");
    }

    @Test
    void combinesAllApplicableDiscounts() {
        assertTotal("1474.70",
                List.of(item("200.00", 11)),
                "vip", "SAVE20PERCENT");
    }

    @Test
    void checksLargeDiscountAfterCustomerDiscount() {
        assertTotal("990.00",
                List.of(item("1100.00", 1)),
                "vip", null);
    }
}
