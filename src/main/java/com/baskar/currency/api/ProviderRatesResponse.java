package com.baskar.currency.api;

import java.time.Instant;
import java.util.Map;

public record ProviderRatesResponse(String base, String date, Map<String, java.math.BigDecimal> rates) {
}
