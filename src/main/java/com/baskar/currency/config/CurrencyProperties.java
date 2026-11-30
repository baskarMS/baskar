package com.baskar.currency.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "currency")
public record CurrencyProperties(List<String> supported) {
    public CurrencyProperties {
        supported = supported == null || supported.isEmpty()
                ? List.of("USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "CNY", "INR", "SGD")
                : supported.stream().map(String::toUpperCase).distinct().toList();
    }
}
