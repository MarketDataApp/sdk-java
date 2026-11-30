package com.marketdata.sdk.options;

import com.marketdata.sdk.Generated;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Parameters for the multi-contract form of {@code /v1/options/quotes/}. Carries a list of one or
 * more OCC option symbols plus the optional historical-window filters shared across them — {@code
 * date}/{@code from}/{@code to}/{@code countback} and the pricing {@code model}. The resource fans
 * out one HTTP request per symbol concurrently (via the SDK's 50-permit {@code AsyncSemaphore}) and
 * returns a {@code Map<String, OptionsQuotesResponse>} so per-symbol status, raw body, and error
 * envelopes stay observable.
 *
 * <p>For a single contract, prefer {@link OptionsQuoteRequest} — clearer intent and one fewer map
 * lookup at the call site.
 */
public final class OptionsQuotesRequest {

  private final List<String> optionSymbols;
  private final @Nullable LocalDate date;
  private final @Nullable LocalDate from;
  private final @Nullable LocalDate to;
  private final @Nullable Integer countback;
  private final @Nullable PricingModel model;

  private OptionsQuotesRequest(Builder b) {
    this.optionSymbols = List.copyOf(b.optionSymbols);
    this.date = b.date;
    this.from = b.from;
    this.to = b.to;
    this.countback = b.countback;
    this.model = b.model;
  }

  /** Shortcut for {@code builder(first, rest...).build()}. */
  public static OptionsQuotesRequest of(String first, String... rest) {
    return builder(first, rest).build();
  }

  /**
   * Start a builder with one or more option symbols. At least one symbol is required; duplicates
   * are kept (each one results in its own HTTP call).
   */
  public static Builder builder(String first, String... rest) {
    Builder b = new Builder();
    b.addSymbol(first);
    for (String s : rest) {
      b.addSymbol(s);
    }
    return b;
  }

  public List<String> optionSymbols() {
    return optionSymbols;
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

  /**
   * Number of quotes to fetch before {@code to} (to its left), or {@code null} when unset. An
   * alternative to {@code from} for bounding the left edge of the window; applied identically to
   * every symbol in the fan-out.
   */
  public @Nullable Integer countback() {
    return countback;
  }

  /**
   * Pricing model of {@code iv} and the Greeks on a historical request ({@link #date}, {@link
   * #from} or {@link #to}); applied identically to every symbol in the fan-out.
   */
  public @Nullable PricingModel model() {
    return model;
  }

  public static final class Builder {
    private final List<String> optionSymbols = new ArrayList<>();
    private @Nullable LocalDate date;
    private @Nullable LocalDate from;
    private @Nullable LocalDate to;
    private @Nullable Integer countback;
    private @Nullable PricingModel model;

    private Builder() {}

    public Builder addSymbol(String optionSymbol) {
      Objects.requireNonNull(optionSymbol, "optionSymbol");
      if (optionSymbol.isEmpty()) {
        throw new IllegalArgumentException("optionSymbol must be non-empty");
      }
      this.optionSymbols.add(optionSymbol);
      return this;
    }

    public Builder date(LocalDate date) {
      this.date = Objects.requireNonNull(date, "date");
      return this;
    }

    public Builder from(LocalDate from) {
      this.from = Objects.requireNonNull(from, "from");
      return this;
    }

    public Builder to(LocalDate to) {
      this.to = Objects.requireNonNull(to, "to");
      return this;
    }

    /**
     * Fetch {@code countback} quotes before {@code to} for each symbol. Must be positive; mutually
     * exclusive with {@code date} and with {@code from} (per the API: "if you use from, countback
     * is not required"). Pair it with {@code to} to anchor the window.
     */
    public Builder countback(int countback) {
      this.countback = countback;
      return this;
    }

    /**
     * Pricing model of {@code iv} and the Greeks on a historical request, applied to every symbol.
     * Requires {@link #date}, {@link #from} or {@link #to}: on a current quote the API answers 400,
     * and so it does for a {@link #countback} without {@link #to}. Paid plans only: the API answers
     * 402 on a free or trial plan, or without a token. Both surface as {@link
     * com.marketdata.sdk.exception.BadRequestError}. See {@link PricingModel}.
     */
    public Builder model(PricingModel model) {
      this.model = Objects.requireNonNull(model, "model");
      return this;
    }

    // @Generated: the empty-symbols guard is unreachable — builder(first, ...) always seeds one
    // symbol and the constructor is private, so the list is never empty here.
    @Generated
    public OptionsQuotesRequest build() {
      if (optionSymbols.isEmpty()) {
        throw new IllegalArgumentException("at least one optionSymbol is required");
      }
      OptionsQuoteRequest.validateWindow(date, from, to, countback);
      return new OptionsQuotesRequest(this);
    }
  }
}
