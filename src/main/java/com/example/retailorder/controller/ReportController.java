package com.example.retailorder.controller;

import com.example.retailorder.dto.SalesReportDto;
import com.example.retailorder.service.ReportService;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {

        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public SalesReportDto getSalesReport(
            @RequestParam String from,
            @RequestParam String to) {

        return reportService.getSalesReport(
                LocalDate.parse(from),
                LocalDate.parse(to));
    }
}
