package org.order.app.controller;

import org.order.app.dto.OrderRequest;
import org.order.app.dto.OrderResponse;
import org.order.app.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest request) {
    	OrderResponse placedOrder = orderService.placeOrder(request);
        return ResponseEntity.ok(placedOrder);
    }
}
