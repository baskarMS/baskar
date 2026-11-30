package com.baskar.currency.api;

import java.time.Instant;

public record RefreshResponse(String baseCurrency, int ratesStored, Instant fetchedAt) {
}
