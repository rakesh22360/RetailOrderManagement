package com.example.retailorder.service;

import com.example.retailorder.dto.SalesReportDto;
import com.example.retailorder.model.Order;
import com.example.retailorder.model.OrderItem;
import com.example.retailorder.repository.OrderRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Sales report by date range
    public SalesReportDto getSalesReport(LocalDate fromDate, LocalDate toDate) {

        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.atTime(23, 59, 59);

        List<Order> orders =
                orderRepository.findByOrderDateBetween(start, end);

        SalesReportDto report = new SalesReportDto();

        report.setFromDate(fromDate.toString());
        report.setToDate(toDate.toString());

        int totalOrders = orders.size();
        int totalItems = 0;
        double totalRevenue = 0;

        for (Order order : orders) {

            totalRevenue += order.getTotalAmount().doubleValue();

            for (OrderItem item : order.getOrderItems()) {

                totalItems += item.getQuantity();
            }
        }

        double avgOrderValue = totalOrders == 0 ? 0 : totalRevenue / totalOrders;

        report.setTotalOrders(totalOrders);
        report.setTotalItemsSold(totalItems);
        report.setTotalRevenue(totalRevenue);
        report.setAverageOrderValue(avgOrderValue);

        return report;
    }

}
