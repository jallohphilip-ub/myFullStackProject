package com.creditsociety.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "app.currency")
@Data
public class CurrencyConfig {
    
    private String code = "NLE";
    private String symbol = "Le";
    
    public String formatAmount(java.math.BigDecimal amount) {
        return symbol + " " + String.format("%,.2f", amount);
    }
}