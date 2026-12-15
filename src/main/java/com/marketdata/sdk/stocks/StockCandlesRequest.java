package com.marketdata.sdk.stocks;

import java.time.LocalDate;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Parameters for {@code GET /v1/stocks/candles/{resolution}/{symbol}/}. The {@link StockResolution}
 * and the ticker {@code symbol} are required; the rest bound the window and tune
 * adjustment/exchange resolution.
 *
 * <p>Window rules (enforced in {@link Builder#build()}): {@code date} selects a single trading day
 * and is incompatible with {@code from}/{@code to}/{@code countback}; {@code countback} pairs with
 * {@code to} (not {@code from}) and must be positive.
 */
public final class StockCandlesRequest {

  private final StockResolution resolution;
  private final String symbol;
  private final @Nullable LocalDate date;
  private final @Nullable LocalDate from;
  private final @Nullable LocalDate to;
  private final @Nullable Integer countback;
  private final @Nullable String exchange;
  private final @Nullable Boolean extended;
  private final @Nullable String country;
  private final @Nullable Boolean adjustSplits;
  private final @Nullable Boolean adjustDividends;
  private final @Nullable Boolean premarket;
  private final @Nullable Boolean regular;
  private final @Nullable Boolean postmarket;
  private final @Nullable Boolean overnight;

  private StockCandlesRequest(Builder b) {
    this.resolution = b.resolution;
    this.symbol = b.symbol;
    this.date = b.date;
    this.from = b.from;
    this.to = b.to;
    this.countback = b.countback;
    this.exchange = b.exchange;
    this.extended = b.extended;
    this.country = b.country;
    this.adjustSplits = b.adjustSplits;
    this.adjustDividends = b.adjustDividends;
    this.premarket = b.premarket;
    this.regular = b.regular;
    this.postmarket = b.postmarket;
    this.overnight = b.overnight;
  }

  /** Shortcut for {@code builder(resolution, symbol).build()}. */
  public static StockCandlesRequest of(StockResolution resolution, String symbol) {
    return builder(resolution, symbol).build();
  }

  public static Builder builder(StockResolution resolution, String symbol) {
    return new Builder(resolution, symbol);
  }

  public StockResolution resolution() {
    return resolution;
  }

  public String symbol() {
    return symbol;
  }

  public @Nullable LocalDate date() {
    return date;
  }

  public @Nullable LocalDate from() {
    return from;
  }

  public @Nullable LocalDate to() {
    return to;
  }

  public @Nullable Integer countback() {
    return countback;
  }

  public @Nullable String exchange() {
    return exchange;
  }

  public @Nullable Boolean extended() {
    return extended;
  }

  public @Nullable String country() {
    return country;
  }

  public @Nullable Boolean adjustSplits() {
    return adjustSplits;
  }

  public @Nullable Boolean adjustDividends() {
    return adjustDividends;
  }

  public @Nullable Boolean premarket() {
    return premarket;
  }

  public @Nullable Boolean regular() {
    return regular;
  }

  public @Nullable Boolean postmarket() {
    return postmarket;
  }

  public @Nullable Boolean overnight() {
    return overnight;
  }

  public static final class Builder {
    private final StockResolution resolution;
    private final String symbol;
    private @Nullable LocalDate date;
    private @Nullable LocalDate from;
    private @Nullable LocalDate to;
    private @Nullable Integer countback;
    private @Nullable String exchange;
    private @Nullable Boolean extended;
    private @Nullable String country;
    private @Nullable Boolean adjustSplits;
    private @Nullable Boolean adjustDividends;
    private @Nullable Boolean premarket;
    private @Nullable Boolean regular;
    private @Nullable Boolean postmarket;
    private @Nullable Boolean overnight;

    private Builder(StockResolution resolution, String symbol) {
      this.resolution = Objects.requireNonNull(resolution, "resolution");
      this.symbol = Objects.requireNonNull(symbol, "symbol");
    }

    /**
     * Look up candles for a single trading day. Exclusive with {@code from}/{@code to}/countback.
     */
    public Builder date(LocalDate date) {
      this.date = Objects.requireNonNull(date, "date");
      return this;
    }

    /** The leftmost candle (inclusive). */
    public Builder from(LocalDate from) {
      this.from = Objects.requireNonNull(from, "from");
      return this;
    }

    /** The rightmost candle (exclusive). */
    public Builder to(LocalDate to) {
      this.to = Objects.requireNonNull(to, "to");
      return this;
    }

    /** Fetch {@code countback} candles before {@code to}. Positive; pair with {@code to}. */
    public Builder countback(int countback) {
      this.countback = countback;
      return this;
    }

    /** Disambiguate the exchange (acronym, MIC code, or two-digit Yahoo code). */
    public Builder exchange(String exchange) {
      this.exchange = Objects.requireNonNull(exchange, "exchange");
      return this;
    }

    /** Include extended-hours sessions on intraday candles (daily never returns extended). */
    public Builder extended(boolean extended) {
      this.extended = extended;
      return this;
    }

    /** Disambiguate the exchange country (two-digit ISO 3166 code). */
    public Builder country(String country) {
      this.country = Objects.requireNonNull(country, "country");
      return this;
    }

    /** Adjust for splits (daily default true, intraday default false). */
    public Builder adjustSplits(boolean adjustSplits) {
      this.adjustSplits = adjustSplits;
      return this;
    }

    /** Adjust for dividends (daily default true, intraday default false). */
    public Builder adjustDividends(boolean adjustDividends) {
      this.adjustDividends = adjustDividends;
      return this;
    }

    /**
     * Include the pre-market session (04:00-09:30 ET) in intraday candles. Intraday resolutions
     * only (daily/weekly/monthly/yearly return HTTP 400) and cannot be combined with {@code
     * extended=true} (HTTP 400). Default: {@code false}.
     */
    public Builder premarket(boolean premarket) {
      this.premarket = premarket;
      return this;
    }

    /**
     * Include the regular session (09:30-16:00 ET, or to the early close) in intraday candles. Set
     * to {@code false} to return only the other sessions selected. Intraday resolutions only
     * (daily/weekly/monthly/yearly return HTTP 400) and cannot be combined with {@code
     * extended=true} (HTTP 400). Default: {@code true}.
     */
    public Builder regular(boolean regular) {
      this.regular = regular;
      return this;
    }

    /**
     * Include the post-market session (16:00-20:00 ET, or from the early close to 17:00 ET) in
     * intraday candles. Intraday resolutions only (daily/weekly/monthly/yearly return HTTP 400) and
     * cannot be combined with {@code extended=true} (HTTP 400). Default: {@code false}.
     */
    public Builder postmarket(boolean postmarket) {
      this.postmarket = postmarket;
      return this;
    }

    /**
     * Include the overnight session (21:00-04:00 ET) in intraday candles. Intraday resolutions only
     * (daily/weekly/monthly/yearly return HTTP 400) and cannot be combined with {@code
     * extended=true} (HTTP 400). Default: {@code false}.
     *
     * <p>When selected ({@code overnight=true} or {@code extended=true}), a trading date's candles
     * start at 21:00 ET on the calendar day before it (Sunday for Monday), so a date-only {@code
     * from}/{@code to}/{@code date} — which selects trading dates — includes the preceding
     * Sunday-evening overnight candles for a Monday. A timestamp stays an instant.
     */
    public Builder overnight(boolean overnight) {
      this.overnight = overnight;
      return this;
    }

    public StockCandlesRequest build() {
      StockRequests.requireNonEmpty(symbol, "symbol");
      StockRequests.validateWindow(date, from, to, countback);
      return new StockCandlesRequest(this);
    }
  }
}
