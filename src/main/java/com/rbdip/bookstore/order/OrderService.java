
package com.rbdip.bookstore.order;

import com.rbdip.bookstore.customer.Customer;
import com.rbdip.bookstore.customer.CustomerRepository;
import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final String DEFAULT_CUSTOMER_TYPE = "regular";
    private static final String NEW_ORDER_STATUS = "new";

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;

    private final PricingCalculator pricingCalculator =
            new PricingCalculator();

    private final OrderValidator validator =
            new OrderValidator();

    private final OrderNotificationService notificationService =
            new OrderNotificationService();

    public OrderService(
            ProductRepository productRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository) {

        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        validator.validate(request);

        List<Product> products = new ArrayList<>();
        List<PricingCalculator.LineItem> lineItems = new ArrayList<>();

        prepareItems(request, products, lineItems);

        BigDecimal total = pricingCalculator.calculateOrderTotal(
                lineItems,
                getCustomerType(request),
                request.couponCode());

        Order order = saveOrder(request);

        saveOrderItems(order, products, lineItems);

        notificationService.sendConfirmationEmail(
                request.customerFullName(), order.getId(), total);

        return order;
    }

    private void prepareItems(
            CreateOrderRequest request,
            List<Product> products,
            List<PricingCalculator.LineItem> lineItems) {

        for (CreateOrderRequest.Item raw : request.items()) {
            Product product = productRepository.findById(raw.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "product " + raw.productId() + " not found"));

            int quantity = validator.validateQuantity(raw.quantity());

            products.add(product);

            lineItems.add(new PricingCalculator.LineItem(
                    product.getPrice(), quantity));
        }
    }

    private String getCustomerType(CreateOrderRequest request) {
        return request.customerType() == null
                ? DEFAULT_CUSTOMER_TYPE
                : request.customerType();
    }

    private Customer findOrCreateCustomer(CreateOrderRequest request) {
        return customerRepository
                .findFirstByFullNameAndAddressAndPhone(
                        request.customerFullName(),
                        request.customerAddress(),
                        request.customerPhone())
                .orElseGet(() -> customerRepository.save(
                        new Customer(
                                request.customerFullName(),
                                request.customerAddress(),
                                request.customerPhone())));
    }

    private Order saveOrder(CreateOrderRequest request) {
        Customer customer = findOrCreateCustomer(request);

        Order order = new Order(customer, NEW_ORDER_STATUS);

        return orderRepository.save(order);
    }

    private void saveOrderItems(
            Order order,
            List<Product> products,
            List<PricingCalculator.LineItem> lineItems) {

        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);

            orderItemRepository.save(new OrderItem(
                    order.getId(),
                    product,
                    lineItems.get(i).quantity()));
        }
    }
}
