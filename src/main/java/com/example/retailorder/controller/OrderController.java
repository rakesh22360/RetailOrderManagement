package com.example.retailorder.controller;

import com.example.retailorder.model.Order;
import com.example.retailorder.dto.OrderRequestDto;
import com.example.retailorder.service.OrderService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {

        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> getAllOrders() {

        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {

        return orderService.getOrderById(id);
    }

    @PostMapping
    public Order createOrder(@RequestBody OrderRequestDto request) {

        return orderService.createOrder(request);
    }

    @PutMapping("/{id}/status")
    public Order updateOrderStatus(@PathVariable Long id,
                                   @RequestParam String status) {

        return orderService.updateOrderStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public void cancelOrder(@PathVariable Long id) {

        orderService.cancelOrder(id);
    }
}
