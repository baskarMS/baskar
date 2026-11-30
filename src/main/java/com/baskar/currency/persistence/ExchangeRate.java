package com.baskar.currency.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "exchange_rates", uniqueConstraints =
        @UniqueConstraint(name = "uk_exchange_rate_pair", columnNames = {"base_currency", "target_currency"}))
public class ExchangeRate {
    @Id
    private String id;

    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;

    @Column(name = "target_currency", nullable = false, length = 3)
    private String targetCurrency;

    @Column(nullable = false, precision = 20, scale = 10)
    private BigDecimal rate;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    protected ExchangeRate() {
    }

    public ExchangeRate(String baseCurrency, String targetCurrency, BigDecimal rate, Instant fetchedAt) {
        this.id = baseCurrency + "_" + targetCurrency;
        this.baseCurrency = baseCurrency;
        this.targetCurrency = targetCurrency;
        this.rate = rate;
        this.fetchedAt = fetchedAt;
    }

    public String getId() { return id; }
    public String getBaseCurrency() { return baseCurrency; }
    public String getTargetCurrency() { return targetCurrency; }
    public BigDecimal getRate() { return rate; }
    public Instant getFetchedAt() { return fetchedAt; }

    public void update(BigDecimal newRate, Instant timestamp) {
        this.rate = newRate;
        this.fetchedAt = timestamp;
    }
}
