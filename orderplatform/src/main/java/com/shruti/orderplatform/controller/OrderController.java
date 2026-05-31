package com.shruti.orderplatform.controller;

import com.shruti.orderplatform.entity.Order;
import com.shruti.orderplatform.service.OrderService;
import com.shruti.orderplatform.service.OrderService.OrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders — place a new order
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody PlaceOrderRequest request) {
        Order order = orderService.placeOrder(
                request.customerId(),
                request.shippingAddress(),
                request.items()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // GET /api/orders/{id} — get order with items
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderWithItems(id));
    }

    // GET /api/orders/customer/{customerId} — get all orders for customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
    }

    // PATCH /api/orders/{id}/status — update order status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id,
                                              @RequestParam Order.Status status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    // DELETE /api/orders/{id} — cancel order
    @DeleteMapping("/{id}")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    // Inner record for request body
    public record PlaceOrderRequest(
            Long customerId,
            String shippingAddress,
            List<OrderRequest> items
    ) {}
}
