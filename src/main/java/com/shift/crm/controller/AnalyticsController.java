package com.shift.crm.controller;

import com.shift.crm.dto.SellerResponse;
import com.shift.crm.enums.PeriodType;
import com.shift.crm.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/most-productive-seller")
    public SellerResponse getMostProductive(
            @RequestParam PeriodType period,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime referenceDate) {
        return analyticsService.getMostProductiveSeller(period, referenceDate);
    }

    @GetMapping("/sellers-below-threshold")
    public List<SellerResponse> getBelowThreshold(
            @RequestParam BigDecimal amount,
            @RequestParam PeriodType period,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime referenceDate) {
        return analyticsService.getSellersBelowThreshold(amount, period, referenceDate);
    }

    @GetMapping("/best-period/{sellerId}")
    public LocalDateTime getBestPeriod(@PathVariable Long sellerId) {
        return analyticsService.getBestPeriodForSeller(sellerId);
    }
}