package com.baskar.currency.api;

import com.baskar.currency.service.CurrencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyController.class)
@Import(ApiExceptionHandler.class)
class CurrencyControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean CurrencyService service;

    @Test
    void convertEndpointReturnsConversionResult() throws Exception {
        when(service.convert("USD", "EUR", new BigDecimal("10")))
                .thenReturn(new ConversionResponse("USD", "EUR", new BigDecimal("10"),
                        new BigDecimal("9.23"), new BigDecimal("0.9234")));

        mockMvc.perform(get("/api/currency/convert").param("from", "USD").param("to", "EUR").param("amount", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromCurrency").value("USD"))
                .andExpect(jsonPath("$.toCurrency").value("EUR"))
                .andExpect(jsonPath("$.convertedAmount").value(9.23))
                .andExpect(jsonPath("$.exchangeValue").value(0.9234));
    }

    @Test
    void refreshEndpointReturnsStoredRateCount() throws Exception {
        when(service.refreshRates("USD")).thenReturn(new RefreshResponse("USD", 10, Instant.parse("2026-01-01T00:00:00Z")));
        mockMvc.perform(get("/api/exchange-rates/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.ratesStored").value(10));
    }
}
