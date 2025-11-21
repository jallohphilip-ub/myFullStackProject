package com.creditsociety.controller;

import com.creditsociety.manager.CreditSocietyManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class DashboardController {
    
    private final CreditSocietyManager creditSocietyManager;
    
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        log.info("GET request to fetch dashboard data");
        try {
            Map<String, Object> dashboardData = creditSocietyManager.getSocietyDashboard();
            return ResponseEntity.ok(dashboardData);
        } catch (Exception e) {
            log.error("Error fetching dashboard data: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @RequestMapping(value = "/process-monthly-interest", method = RequestMethod.POST)
    public ResponseEntity<Void> processMonthlyInterest() {
        log.info("POST request to process monthly interest");
        try {
            creditSocietyManager.processMonthlyInterest();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error processing monthly interest: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}