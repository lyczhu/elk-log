package com.lawyus.elk.controller;

import com.lawyus.elk.service.OrderReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/orders/reports")
public class OrderReportController {

    private static final Logger logger = LoggerFactory.getLogger(OrderReportController.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private OrderReportService orderReportService;

    @Autowired
    @Qualifier("taskExecutor")
    private TaskExecutor taskExecutor;

    @PostMapping("/sales")
    public ResponseEntity<String> generateSalesReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        logger.info("Received request to generate sales report from {} to {}", startDate, endDate);

        // 日期格式非法时由 GlobalExceptionHandler 统一返回 400
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);

        // 异步执行报告生成（使用带 MDC 传播的线程池，替代裸线程）
        taskExecutor.execute(() -> orderReportService.generateSalesReport(start, end));

        logger.info("Sales report generation job started successfully");
        return ResponseEntity.accepted().body("Report generation started");
    }

    @PostMapping("/export")
    public ResponseEntity<String> exportReport(@RequestBody String reportData) {
        logger.info("Received request to export report data ({} characters)", reportData.length());

        // 异步执行导出（使用带 MDC 传播的线程池，替代裸线程）
        taskExecutor.execute(() -> orderReportService.exportReportToExternalSystem(reportData));

        logger.info("Report export job started successfully");
        return ResponseEntity.accepted().body("Export started");
    }
}
