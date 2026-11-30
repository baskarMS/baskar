package com.baskar.currency.service;

import com.baskar.currency.api.ProviderRatesResponse;
import com.baskar.currency.config.CurrencyProperties;
import com.baskar.currency.persistence.ExchangeRate;
import com.baskar.currency.persistence.ExchangeRateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {
    @Mock RestTemplate restTemplate;
    @Mock ExchangeRateRepository repository;
    CurrencyService service;

    @BeforeEach
    void setUp() {
        service = new CurrencyService(restTemplate, repository,
                new CurrencyProperties(java.util.List.of("USD", "EUR", "GBP")));
    }

    @Test
    void refreshCallsProviderAndPersistsConfiguredRates() {
        when(restTemplate.getForObject(anyString(), eq(ProviderRatesResponse.class), eq("USD")))
                .thenReturn(new ProviderRatesResponse("USD", "2026-01-01", Map.of(
                        "EUR", new BigDecimal("0.92"), "GBP", new BigDecimal("0.79"))));
        when(repository.findByBaseCurrencyAndTargetCurrency(eq("USD"), anyString())).thenReturn(Optional.empty());

        var result = service.refreshRates("usd");

        assertEquals(3, result.ratesStored());
        verify(restTemplate).getForObject("https://api.exchangerate-api.com/v4/latest/{base}",
                ProviderRatesResponse.class, "USD");
        verify(repository, times(3)).save(any(ExchangeRate.class));
        ArgumentCaptor<ExchangeRate> captor = ArgumentCaptor.forClass(ExchangeRate.class);
        verify(repository, times(3)).save(captor.capture());
        assertTrue(captor.getAllValues().stream().anyMatch(r -> r.getTargetCurrency().equals("USD")
                && r.getRate().compareTo(BigDecimal.ONE) == 0));
    }

    @Test
    void convertsUsingStoredRateAndRoundsToCents() {
        when(repository.findByBaseCurrencyAndTargetCurrency("USD", "EUR"))
                .thenReturn(Optional.of(new ExchangeRate("USD", "EUR", new BigDecimal("0.9234"), Instant.now())));

        var result = service.convert("usd", "eur", new BigDecimal("10"));

        assertEquals(new BigDecimal("9.23"), result.convertedAmount());
        assertEquals(new BigDecimal("0.9234"), result.exchangeValue());
    }

    @Test
    void reportsProviderFailureAsServiceException() {
        when(restTemplate.getForObject(anyString(), eq(ProviderRatesResponse.class), eq("USD")))
                .thenThrow(new org.springframework.web.client.ResourceAccessException("offline"));
        assertThrows(ExchangeRateProviderException.class, () -> service.refreshRates("USD"));
    }
}
