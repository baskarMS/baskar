package com.baskar.currency.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CurrencyProperties.class)
public class CurrencyPropertiesConfiguration {
}
