package com.example.retailorder.service;

import com.example.retailorder.model.Order;
import com.example.retailorder.model.OrderItem;
import com.example.retailorder.model.Product;
import com.example.retailorder.model.Customer;

import com.example.retailorder.dto.OrderRequestDto;
import com.example.retailorder.dto.OrderItemRequestDto;

import com.example.retailorder.repository.OrderRepository;
import com.example.retailorder.repository.ProductRepository;
import com.example.retailorder.repository.CustomerRepository;

import com.example.retailorder.exception.ResourceNotFoundException;
import com.example.retailorder.exception.InsufficientStockException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    // Constructor Injection
    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    // ✅ Get all orders
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }

    // ✅ Get order by ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id: " + id));
    }

    // ✅ Create Order
    @Transactional
    public Order createOrder(OrderRequestDto request) {

        // Find customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        // Create new order
        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setShippingAddress(request.getShippingAddress());
        order.setPaymentMode(request.getPaymentMode());

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Loop through items
        for (OrderItemRequestDto itemDto : request.getItems()) {

            // Find product
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Product not found with id: " + itemDto.getProductId()));

            // Check stock
            if (product.getStockQuantity() < itemDto.getQuantity()) {

                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName());
            }

            // Create order item
            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setUnitPrice(product.getUnitPrice());

            // Calculate line total
            BigDecimal lineTotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            orderItem.setLineTotal(lineTotal);

            // Add item to order
            order.addOrderItem(orderItem);

            // Reduce product stock
            product.setStockQuantity(
                    product.getStockQuantity() - itemDto.getQuantity());

            productRepository.save(product);

            // Add to total amount
            totalAmount = totalAmount.add(lineTotal);
        }

        // Set order total
        order.setTotalAmount(totalAmount);

        // Save order
        return orderRepository.save(order);
    }

    // ✅ Update Order Status
    public Order updateOrderStatus(Long orderId, String status) {

        Order order = getOrderById(orderId);

        order.setStatus(status);

        return orderRepository.save(order);
    }

    // ✅ Cancel Order (restore stock)
    @Transactional
    public void cancelOrder(Long orderId) {

        Order order = getOrderById(orderId);

        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity() + item.getQuantity());

            productRepository.save(product);
        }

        order.setStatus("CANCELLED");

        orderRepository.save(order);
    }

    // ✅ Generate Order Number
    private String generateOrderNumber() {

        return "ORD-" + System.currentTimeMillis();
    }
}
