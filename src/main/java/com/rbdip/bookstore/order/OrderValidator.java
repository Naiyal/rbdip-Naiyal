
package com.rbdip.bookstore.order;

public class OrderValidator {

    public void validate(CreateOrderRequest request) {
        validateRequired(request.customerFullName(),
                "customerFullName is required");

        validateRequired(request.customerAddress(),
                "customerAddress is required");

        validateItems(request);
    }

    private void validateRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateItems(CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "order must contain at least one item");
        }
    }

    public int validateQuantity(Integer quantity) {
        int value = quantity == null ? 1 : quantity;

        if (value <= 0) {
            throw new IllegalArgumentException(
                    "quantity must be positive");
        }

        return value;
    }
}
