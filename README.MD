# Currency Exchange Microservice

A Java 17 / Spring Boot REST service that fetches the latest rates from ExchangeRate-API, stores rates for ten configured currencies in H2, and converts amounts using the stored rates.

## Requirements

- Java 17+
- Maven 3.8+
- Network access to `api.exchangerate-api.com` to refresh rates

## Run

```bash
mvn spring-boot:run
```

The default database is in-memory H2. It is initialized automatically and data is lost when the process stops. The supported currencies are USD, EUR, GBP, JPY, AUD, CAD, CHF, CNY, INR, and SGD; change `currency.supported` in `src/main/resources/application.properties` to customize this set.

## API

### 1. Fetch and store rates

```http
GET /api/exchange-rates/refresh?base=USD
```

`base` defaults to USD. The service calls `https://api.exchangerate-api.com/v4/latest/{base}` and upserts available rates for the configured currencies. The base-to-base rate is stored as 1. Example response:

```json
{"baseCurrency":"USD","ratesStored":10,"fetchedAt":"2026-11-30T12:00:00Z"}
```

### 2. Convert using stored rates

```http
GET /api/currency/convert?from=USD&to=EUR&amount=25.50
```

Example response:

```json
{
  "fromCurrency": "USD",
  "toCurrency": "EUR",
  "amount": 25.50,
  "convertedAmount": 23.51,
  "exchangeValue": 0.9219
}
```

Conversion is rounded to two decimal places (half up). Refresh rates for the requested `from` currency before converting. Unsupported currencies or invalid amounts return HTTP 400; missing stored rates return 404; provider failures return 502.

## Test

```bash
mvn test
```

Tests cover the provider interaction and persistence behavior at the service layer, as well as the REST endpoints with MockMvc.
