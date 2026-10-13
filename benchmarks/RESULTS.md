# Benchmark results (measured 2026-10-13)

## Test conditions

| Item | Value |
| --- | --- |
| k6 | v0.57.0 (portable binary), local execution |
| Scenario | `constant-arrival-rate`, **200 req/s**, **60s**, `redirects: 0` |
| Traffic | Zipf-like over **1,000** short codes (`benchmarks/data/codes.json`) |
| Host | Windows workstation, Spring Boot on **localhost:8080** |
| DB | **H2 in-memory** (`spring.profiles.active=benchmark`) — not Docker PostgreSQL / Neon |
| Redis (after) | **Redis 5.0.14** on `127.0.0.1:6379` (Windows portable build) |
| Baseline code | Pre-Redis `main` (sync DB read + sync click `save` on every redirect) |
| After code | Redis cache-aside + async click updates |
| Rate limits during load test | Disabled effectively (`100000`/min in `application-benchmark.properties`) |

**Caveats**

- Baseline and after both used H2, so numbers reflect **cache + async analytics**, not remote PostgreSQL latency.
- “After cold” still reported **~100% cache hits** because `POST /shorten` warms Redis before the load test. For a stricter cold test, flush Redis (`FLUSHALL`) immediately before k6.
- k6 summary for these runs includes **p90/p95** and **median**; **p99** was not in the exported trend stats for the baseline/cold/warm runs below.

## Latency and throughput

| Metric | Baseline | After (cold) | After (warm) |
| --- | ---: | ---: | ---: |
| p50 / median (ms) | 2.21 | 2.13 | 2.12 |
| p95 (ms) | 3.22 | 2.79 | 2.83 |
| p99 (ms) | n/a | n/a | n/a |
| Throughput (req/s) | 199.43 | 200.01 | 200.01 |
| Error rate | 0% | 0% | 0% |
| Cache hit ratio | n/a | ~100% | ~100% |

**p95 change (warm vs baseline):** (3.22 − 2.83) / 3.22 ≈ **12.1% lower** latency.

Raw outputs: `results/baseline.json`, `results/after-cold.json`, `results/after-warm.json`, `results/after.json` (copy of warm).

## Rate limiting smoke test

`rate-limit.js` against `benchmark` profile with `app.rate-limit.auth-per-ip-per-minute=5`:

- Observed multiple **`429`** responses with **`Retry-After`** (see console output during run).
- Summary: `results/rate-limit.json` (if present).

## Reproduce

```powershell
# Terminal 1 — Redis (Windows portable or Docker)
redis-server --port 6379

# Terminal 2 — app (after code)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=benchmark

.\benchmarks\seed.ps1
$env:BASE_URL="http://localhost:8080"
$env:SUMMARY_PATH="results/after-warm.json"
k6 run benchmarks/redirect.js
```

For baseline, run the same flow on the commit **before** Redis changes (or compare `results/baseline.json` already captured).
