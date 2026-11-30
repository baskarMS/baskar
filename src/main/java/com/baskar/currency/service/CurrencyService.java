package com.baskar.currency.service;

import com.baskar.currency.api.ConversionResponse;
import com.baskar.currency.api.ProviderRatesResponse;
import com.baskar.currency.api.RefreshResponse;
import com.baskar.currency.config.CurrencyProperties;
import com.baskar.currency.persistence.ExchangeRate;
import com.baskar.currency.persistence.ExchangeRateRepository;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;

@Service
public class CurrencyService {
    private static final String PROVIDER_URL = "https://api.exchangerate-api.com/v4/latest/{base}";
    private static final int AMOUNT_SCALE = 2;

    private final RestTemplate restTemplate;
    private final ExchangeRateRepository repository;
    private final CurrencyProperties properties;

    public CurrencyService(RestTemplate restTemplate, ExchangeRateRepository repository, CurrencyProperties properties) {
        this.restTemplate = restTemplate;
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public RefreshResponse refreshRates(String requestedBase) {
        String base = normalize(requestedBase);
        validateSupported(base);
        final ProviderRatesResponse response;
        try {
            response = restTemplate.getForObject(PROVIDER_URL, ProviderRatesResponse.class, base);
        } catch (RestClientException ex) {
            throw new ExchangeRateProviderException("Unable to retrieve rates from the exchange-rate provider", ex);
        }
        if (response == null || response.rates() == null) {
            throw new ExchangeRateProviderException("Exchange-rate provider returned an empty response");
        }

        Instant fetchedAt = Instant.now();
        int stored = 0;
        for (String target : properties.supported()) {
            BigDecimal rate = response.rates().get(target);
            if (rate == null && target.equals(base)) rate = BigDecimal.ONE;
            if (rate == null) continue;
            ExchangeRate existing = repository.findByBaseCurrencyAndTargetCurrency(base, target)
                    .orElseGet(() -> new ExchangeRate(base, target, rate, fetchedAt));
            existing.update(rate, fetchedAt);
            repository.save(existing);
            stored++;
        }
        if (stored == 0) {
            throw new ExchangeRateProviderException("Provider response contained no configured currency rates");
        }
        return new RefreshResponse(base, stored, fetchedAt);
    }

    @Transactional(readOnly = true)
    public ConversionResponse convert(String from, String to, BigDecimal amount) {
        String fromCurrency = normalize(from);
        String toCurrency = normalize(to);
        validateSupported(fromCurrency);
        validateSupported(toCurrency);
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("amount must be zero or greater");
        }
        ExchangeRate exchangeRate = repository.findByBaseCurrencyAndTargetCurrency(fromCurrency, toCurrency)
                .orElseThrow(() -> new RateNotFoundException("No stored rate for " + fromCurrency + " to " + toCurrency
                        + "; refresh rates for this base currency first"));
        BigDecimal converted = amount.multiply(exchangeRate.getRate()).setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);
        return new ConversionResponse(fromCurrency, toCurrency, amount, converted, exchangeRate.getRate());
    }

    private String normalize(String currency) {
        if (currency == null || !currency.matches("(?i)[a-z]{3}")) {
            throw new IllegalArgumentException("Currency codes must be three letters");
        }
        return currency.toUpperCase(Locale.ROOT);
    }

    private void validateSupported(String currency) {
        if (!properties.supported().contains(currency)) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }
}
