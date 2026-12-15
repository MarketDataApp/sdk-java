# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- `StockCandlesRequest.Builder.premarket(boolean)`, `StockCandlesRequest.Builder.regular(boolean)`,
  `StockCandlesRequest.Builder.postmarket(boolean)`, and `StockCandlesRequest.Builder.overnight(boolean)`
  — session-selection parameters for intraday candles on `/v1/stocks/candles/{resolution}/{symbol}/`
  (API release 5.0.0). Set each to `true` to include that session in the result, `false` to exclude it;
  read them back with `StockCandlesRequest.premarket()`, `StockCandlesRequest.regular()`,
  `StockCandlesRequest.postmarket()`, and `StockCandlesRequest.overnight()`. Intraday resolutions only;
  incompatible with `extended=true`.
- `ExpirationFilter.dteList(int...)`, `ExpirationFilter.dteRange(int, int)`, and
  `ExpirationFilter.dteComparison(StrikeFilter.Operator, int)` — factory methods
  for `/v1/options/chain/` `dte` filtering: comma-separated list of days, closed
  inclusive range, and comparison operators (API release 2.0.0). `<` and `>`
  are strict (the boundary day is excluded); `<=` and `>=` are inclusive.
  Sealed subtypes `ExpirationFilter.DteList`, `ExpirationFilter.DteRange`, and
  `ExpirationFilter.DteComparison` implement these forms. `ExpirationFilter.dte(int)`
  unchanged.
- `PricingModel` — new enum for the `model` parameter of `/v1/options/chain/` and
  `/v1/options/quotes/`, the pricing model of the implied volatility and the Greeks on
  a historical request, with five constants: `BSM`, `BJS`, `CRR`, `BAW`, and `DEFAULT`
  (the same as no model) (API release 3.0.0). Set it with
  `OptionsChainRequest.Builder.model(PricingModel)`,
  `OptionsQuoteRequest.Builder.model(PricingModel)`, or
  `OptionsQuotesRequest.Builder.model(PricingModel)`, which applies it to every symbol
  of the fan-out; `model()` on each request reads it back. Paid plans only (402
  otherwise), and historical requests only (400 on a current one); both surface as
  `BadRequestError`.

## [1.0.0] - 2026-06-29

First stable release of the Market Data Java &amp; Kotlin SDK — a single JVM
artifact, idiomatic from both Java and Kotlin, covering the full v1 API surface
with sync + async parity on every endpoint.

### Added

- **`MarketDataClient`** — no-arg constructor (everything resolved from the
  configuration cascade) and a 4-arg constructor for tests/short-lived runtimes.
  Single shared `HttpClient` (HTTP/2), 99 s request / 2 s connect timeouts,
  `close()` for resource release, and `getRateLimits()`.
- **Configuration cascade** — explicit constructor parameters → `MARKETDATA_*`
  environment variables → `.env` in the working directory → built-in defaults.
  `baseUrl` / `apiVersion` are normalized and validated at construction.
- **Demo mode** — without a token the client omits the `Authorization` header
  and serves public, read-only endpoints; `validateOnStartup` verifies auth on
  construction otherwise.
- **Options resource** (`client.options()`) — `lookup`, `expirations`,
  `strikes`, `quote`, `quotes` (per-symbol fan-out map), and `chain` with the
  full filter surface (sealed `ExpirationFilter` / `StrikeFilter`, greeks,
  `expiration=all`, `countback`).
- **Stocks resource** (`client.stocks()`) — `candles`, `quote`, `quotes` and
  `prices` (batched multi-symbol), `news`, and `earnings`. `StockResolution`
  value type for open-ended resolutions; intraday windows over ~1 year are
  auto-split, fetched concurrently, and merged.
- **Markets resource** (`client.markets()`) — `status`, the exchange
  open/closed calendar with `date` / `from`-`to` / `countback` windowing and
  `country` selection.
- **Funds resource** (`client.funds()`) — `candles`, NAV OHLC series at
  daily-and-up resolutions (`FundResolution`).
- **Utilities resource** (`client.utilities()`) — service `status` and auth
  validation.
- **Universal parameters & formats** — `dateFormat` / `mode` / `limit` /
  `offset` / `columns` set fluently on every resource (immutable configured
  copies), plus an `asCsv()` facet (with `human` / `headers` shaping) for every
  endpoint. `columns` projection enforces the Option A strict-decoding contract.
- **Reliability** — retry with exponential backoff (4 total attempts,
  `Retry-After` honored), client-level and per-response rate-limit snapshots
  with preflight, `/status/` stale-while-revalidate cache gating retries, and a
  50-permit async concurrency pool.
- **Sealed `MarketDataException` hierarchy** — seven canonical subtypes
  (`AuthenticationError`, `BadRequestError`, `NotFoundError`, `RateLimitError`,
  `ServerError`, `NetworkError`, `ParseError`), each carrying support context
  (`requestId`, `requestUrl`, `statusCode`, `timestamp`) and `getSupportInfo()`.
- **First-class Kotlin interop** — `@NullMarked` (JSpecify) on every public
  package, no Kotlin-stdlib or coroutines runtime dependency, SAM callbacks, and
  Kotlin-reserved-word-free public API.
- **Packaging** — MIT license, SemVer, version auto-detected from the JAR
  manifest, published to Maven Central as `app.marketdata:marketdata-sdk-java`.

[Unreleased]: https://github.com/MarketDataApp/sdk-java/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/MarketDataApp/sdk-java/releases/tag/v1.0.0
