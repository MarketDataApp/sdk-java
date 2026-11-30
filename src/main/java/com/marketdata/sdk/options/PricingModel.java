package com.marketdata.sdk.options;

/**
 * Pricing model of the implied volatility and the Greeks on a historical options request — the
 * {@code model} parameter of the chain endpoint and the quotes endpoint.
 *
 * <p>Without a model, American-style contracts use Bjerksund-Stensland and European-style contracts
 * use Black-Scholes-Merton; {@link #DEFAULT} is the same. With {@link #BJS}, {@link #CRR} or {@link
 * #BAW}, European-style contracts use Black-Scholes-Merton.
 *
 * <p>Historical requests only: {@code date} on the chain endpoint; {@code date}, {@code from} or
 * {@code to} on the quotes endpoint. A current request with a model fails with a {@link
 * com.marketdata.sdk.exception.BadRequestError} (status 400).
 *
 * <p>Paid plans only: on a free or trial plan, or without a token (also for the demo symbol AAPL),
 * the request fails with a {@link com.marketdata.sdk.exception.BadRequestError} (status 402).
 */
public enum PricingModel {
  /** Black-Scholes-Merton for every contract. */
  BSM("bsm"),
  /** Bjerksund-Stensland for American-style contracts. */
  BJS("bjs"),
  /** Cox-Ross-Rubinstein (a binomial tree) for American-style contracts. */
  CRR("crr"),
  /** Barone-Adesi-Whaley for American-style contracts. */
  BAW("baw"),
  /** The default models, the same as no model. */
  DEFAULT("default");

  private final String wireValue;

  PricingModel(String wireValue) {
    this.wireValue = wireValue;
  }

  /** The lowercase token the API uses on the wire. */
  public String wireValue() {
    return wireValue;
  }
}
