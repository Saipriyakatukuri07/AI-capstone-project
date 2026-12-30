package com.bookworm.store.config;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(BigDecimal taxRate, BigDecimal deliveryCharge) {
}
