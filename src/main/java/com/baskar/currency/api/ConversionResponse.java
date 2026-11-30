package com.baskar.currency.api;

import java.math.BigDecimal;

public record ConversionResponse(String fromCurrency, String toCurrency, BigDecimal amount,
                                 BigDecimal convertedAmount, BigDecimal exchangeValue) {
}
