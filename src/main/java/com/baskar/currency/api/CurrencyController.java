package com.baskar.currency.api;

import com.baskar.currency.service.CurrencyService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class CurrencyController {
    private final CurrencyService service;

    public CurrencyController(CurrencyService service) { this.service = service; }

    @GetMapping("/exchange-rates/refresh")
    public RefreshResponse refresh(@RequestParam(defaultValue = "USD")
                                   @Pattern(regexp = "(?i)[a-z]{3}") String base) {
        return service.refreshRates(base);
    }

    @GetMapping("/currency/convert")
    public ConversionResponse convert(
            @RequestParam("from") @Pattern(regexp = "(?i)[a-z]{3}") String from,
            @RequestParam("to") @Pattern(regexp = "(?i)[a-z]{3}") String to,
            @RequestParam @DecimalMin(value = "0", inclusive = true) BigDecimal amount) {
        return service.convert(from, to, amount);
    }
}
