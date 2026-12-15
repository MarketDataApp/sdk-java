# Stock Candles (Java SDK)

Retrieve historical OHLCV (open/high/low/close/volume) candles for a stock symbol.

## Making Requests

Use the `candles()` method on the `stocks` resource. Build the request with `StockCandlesRequest`, passing a `StockResolution` and a symbol. For large intraday ranges the SDK automatically splits the request into year-sized chunks, fetches them concurrently, and merges the results.

```java
StockCandlesResponse candles(StockCandlesRequest request)
CompletableFuture<StockCandlesResponse> candlesAsync(StockCandlesRequest request)
```

### StockCandlesRequest

```java
// Factory — all-defaults form:
StockCandlesRequest.of(StockResolution resolution, String symbol)

// Builder — for date windows and adjustments:
StockCandlesRequest.builder(StockResolution resolution, String symbol)
    .date(LocalDate date)                 // a single trading day
    .from(LocalDate from)                 // window start (inclusive)
    .to(LocalDate to)                     // window end (exclusive)
    .countback(int n)                     // N candles before `to` (instead of `from`)
    .exchange(String exchange)            // disambiguate exchange
    .extended(boolean extended)           // include extended-hours bars (intraday)
    .country(String country)              // exchange country (ISO 3166, 2-letter)
    .adjustSplits(boolean adjust)         // default: true for daily
    .adjustDividends(boolean adjust)      // default: true for daily
    .premarket(boolean premarket)         // include 04:00-09:30 ET bars (intraday). Default: false
    .regular(boolean regular)             // include 09:30-16:00 ET bars (intraday). Default: true
    .postmarket(boolean postmarket)       // include 16:00-20:00 ET bars (intraday). Default: false
    .overnight(boolean overnight)         // include 21:00-04:00 ET bars (intraday). Default: false
    .build()
```

`premarket`, `regular`, `postmarket` and `overnight` are intraday-only — daily/weekly/monthly/yearly
resolutions return HTTP 400 — and each returns HTTP 400 if combined with `extended=true`. When the
overnight session is selected (`overnight(true)` or `extended(true)`), a trading date's candles start
at 21:00 ET on the calendar day before it (Sunday for Monday), so a date-only `from`/`to`/`date`
(which selects trading dates) includes the preceding Sunday-evening overnight candles for a Monday. A
timestamp bound stays an instant.

### StockResolution

A value type for the candle interval:

```java
StockResolution.DAILY        // also WEEKLY, MONTHLY, YEARLY
StockResolution.minutes(5)   // 5-minute bars
StockResolution.hours(1)     // hourly bars
StockResolution.days(1)
StockResolution.of("1H")     // any raw wire token
```

#### Returns

`StockCandlesResponse` wrapping `List<StockCandle>`:

```java
public record StockCandle(
    @Nullable ZonedDateTime time,   // bar opening moment (America/New_York)
    @Nullable Double open,
    @Nullable Double high,
    @Nullable Double low,
    @Nullable Double close,
    @Nullable Long volume)
```

## Examples

### Java

```java
import com.marketdata.sdk.MarketDataClient;
import com.marketdata.sdk.stocks.StockCandle;
import com.marketdata.sdk.stocks.StockCandlesRequest;
import com.marketdata.sdk.stocks.StockResolution;
import java.time.LocalDate;

try (MarketDataClient client = new MarketDataClient()) {

  // Daily candles over a date range.
  var candles = client.stocks().candles(
      StockCandlesRequest.builder(StockResolution.DAILY, "AAPL")
          .from(LocalDate.now().minusWeeks(1))
          .to(LocalDate.now())
          .build());

  for (StockCandle bar : candles.values()) {
    System.out.printf("%s  O=%.2f H=%.2f L=%.2f C=%.2f V=%d%n",
        bar.time(), bar.open(), bar.high(), bar.low(), bar.close(), bar.volume());
  }

  // The last 10 sessions, using countback instead of a left edge.
  var lastTen = client.stocks().candles(
      StockCandlesRequest.builder(StockResolution.DAILY, "AAPL")
          .to(LocalDate.now())
          .countback(10)
          .build());

  // Intraday pre-market and post-market bars, with the regular session excluded.
  var sessions = client.stocks().candles(
      StockCandlesRequest.builder(StockResolution.minutes(5), "AAPL")
          .from(LocalDate.now().minusDays(1))
          .to(LocalDate.now())
          .premarket(true)
          .regular(false)
          .postmarket(true)
          .build());
}
```

### Kotlin

```kotlin
import com.marketdata.sdk.MarketDataClient
import com.marketdata.sdk.stocks.StockCandlesRequest
import com.marketdata.sdk.stocks.StockResolution
import java.time.LocalDate

MarketDataClient().use { client ->
    val candles = client.stocks().candles(
        StockCandlesRequest.builder(StockResolution.DAILY, "AAPL")
            .from(LocalDate.now().minusWeeks(1))
            .to(LocalDate.now())
            .build())

    for (bar in candles.values()) {
        println("${bar.time()} O=${bar.open()} C=${bar.close()} V=${bar.volume()}")
    }

    // Intraday pre-market and post-market bars, with the regular session excluded.
    val sessions = client.stocks().candles(
        StockCandlesRequest.builder(StockResolution.minutes(5), "AAPL")
            .from(LocalDate.now().minusDays(1))
            .to(LocalDate.now())
            .premarket(true)
            .regular(false)
            .postmarket(true)
            .build())
}
```

For CSV output, call `client.stocks().asCsv().candles(...)` and read `.csv()`. See [Settings](../settings.md#csv-output).
