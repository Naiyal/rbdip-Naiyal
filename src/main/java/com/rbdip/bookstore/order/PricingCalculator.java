
package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class PricingCalculator {

    private static final int BULK_QUANTITY = 10;
    private static final int PRICE_SCALE = 2;

    private static final String VIP = "vip";
    private static final String WHOLESALE = "wholesale";
    private static final String SAVE_10 = "SAVE10";
    private static final String SAVE_20_PERCENT = "SAVE20PERCENT";

    private static final BigDecimal BULK_FACTOR = new BigDecimal("0.95");
    private static final BigDecimal VIP_FACTOR = new BigDecimal("0.90");
    private static final BigDecimal WHOLESALE_FACTOR = new BigDecimal("0.85");
    private static final BigDecimal COUPON_FACTOR = new BigDecimal("0.80");
    private static final BigDecimal LARGE_ORDER_FACTOR = new BigDecimal("0.98");
    private static final BigDecimal LARGE_ORDER_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal FIXED_DISCOUNT = BigDecimal.TEN;

    public record LineItem(BigDecimal price, int quantity) {
    }

    public BigDecimal calculateOrderTotal(
            List<LineItem> items,
            String customerType,
            String couponCode) {

        BigDecimal total = calculateSubtotal(items);
        total = applyCustomerDiscount(total, customerType);
        total = applyCoupon(total, couponCode);
        total = total.max(BigDecimal.ZERO);
        total = applyLargeOrderDiscount(total);

        return total.setScale(PRICE_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSubtotal(List<LineItem> items) {
        BigDecimal total = BigDecimal.ZERO;

        for (LineItem item : items) {
            BigDecimal linePrice = item.price()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            if (item.quantity() > BULK_QUANTITY) {
                linePrice = linePrice.multiply(BULK_FACTOR);
            }

            total = total.add(linePrice);
        }

        return total;
    }

    private BigDecimal applyCustomerDiscount(
            BigDecimal total, String customerType) {

        if (VIP.equals(customerType)) {
            return total.multiply(VIP_FACTOR);
        }

        if (WHOLESALE.equals(customerType)) {
            return total.multiply(WHOLESALE_FACTOR);
        }

        return total;
    }

    private BigDecimal applyCoupon(
            BigDecimal total, String couponCode) {

        if (SAVE_10.equals(couponCode)) {
            return total.subtract(FIXED_DISCOUNT);
        }

        if (SAVE_20_PERCENT.equals(couponCode)) {
            return total.multiply(COUPON_FACTOR);
        }

        return total;
    }

    private BigDecimal applyLargeOrderDiscount(BigDecimal total) {
        if (total.compareTo(LARGE_ORDER_THRESHOLD) > 0) {
            return total.multiply(LARGE_ORDER_FACTOR);
        }

        return total;
    }
}
