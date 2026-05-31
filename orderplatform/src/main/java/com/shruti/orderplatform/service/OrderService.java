package com.shruti.orderplatform.service;

import com.shruti.orderplatform.entity.Customer;
import com.shruti.orderplatform.entity.Order;
import com.shruti.orderplatform.entity.OrderItem;
import com.shruti.orderplatform.entity.Product;
import com.shruti.orderplatform.repository.CustomerRepository;
import com.shruti.orderplatform.repository.OrderRepository;
import com.shruti.orderplatform.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    // Constructor injection — preferred over @Autowired
    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    // ── Place a new order ──────────────────────────────────────────
    @Transactional
    public Order placeOrder(Long customerId, String shippingAddress,
                            List<OrderRequest> items) {

        // 1. Validate customer exists
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerId));

        // 2. Build order
        Order order = new Order();
        order.setCustomer(customer);
        order.setShippingAddress(shippingAddress);
        order.setStatus(Order.Status.PENDING);

        // 3. Process each item — validate stock, snapshot price
        BigDecimal total = BigDecimal.ZERO;

        for (OrderRequest req : items) {
            Product product = productRepository.findById(req.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + req.productId()));

            // Stock check
            if (product.getStock() < req.quantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            // Deduct stock
            product.setStock(product.getStock() - req.quantity());
            productRepository.save(product);

            // Build line item
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setSize(req.size());
            item.setQuantity(req.quantity());
            item.setUnitPrice(product.getPrice()); // snapshot price

            order.getOrderItems().add(item);
            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(req.quantity())));
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    // ── Get all orders for a customer ──────────────────────────────
    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    // ── Get single order with its items ───────────────────────────
    @Transactional(readOnly = true)
    public Order getOrderWithItems(Long orderId) {
        Order order = orderRepository.findByIdWithItems(orderId);
        if (order == null) throw new RuntimeException("Order not found: " + orderId);
        return order;
    }

    // ── Update order status ────────────────────────────────────────
    @Transactional
    public Order updateStatus(Long orderId, Order.Status newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // ── Cancel order + restore stock ───────────────────────────────
    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findByIdWithItems(orderId);
        if (order == null) throw new RuntimeException("Order not found: " + orderId);

        if (order.getStatus() == Order.Status.SHIPPED ||
                order.getStatus() == Order.Status.DELIVERED) {
            throw new RuntimeException("Cannot cancel order in status: " + order.getStatus());
        }

        // Restore stock for each item
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(Order.Status.CANCELLED);
        return orderRepository.save(order);
    }

    // ── Inner record for order request ────────────────────────────
    public record OrderRequest(Long productId, String size, int quantity) {}
}