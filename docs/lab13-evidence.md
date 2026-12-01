# Lab 13 Performance Evidence (Variant 3: 400 ms delay, Tomcat pool 25, concurrency 200)

## Computed Ceiling (Little's Law)
- Platform threads (pool = 25, delay = 0.4 s): `25 / 0.4 = 62.5 req/s`
- Virtual threads / Non-blocking WebFlux at concurrency 200 (delay = 0.4 s): `200 / 0.4 = 500.0 req/s`
- Blocking on Netty event loop (~10 event-loop threads, delay = 0.4 s): `~10 / 0.4 = 25.0 req/s`

## Results

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
| --- | ---: | ---: | ---: | ---: | ---: |
| MVC, platform threads (pool of 25) | 200 | 61.71 | 3234.80 | 3650.00 | 0 |
| MVC, virtual threads | 200 | 482.22 | 412.66 | 425.05 | 0 |
| WebFlux, Mono.delay | 200 | 490.52 | 406.03 | 424.32 | 0 |
| WebFlux, Thread.sleep on the event loop | 200 | 24.73 | 7678.60 | 31119.20 | 0 |
| WebFlux, sleep on boundedElastic | 200 | 235.42 | 806.00 | 1617.60 | 0 |

## Analysis
1. By Little's law ($L = \lambda \cdot W$), the platform Tomcat pool of 25 threads with a 0.4 s sleep caps throughput at `25 / 0.4 = 62.5 req/s`, and the measurement reached `61.71 req/s` with `p50` around `3.23 s` because queued requests waited through multiple 0.4 s cycles.
2. Enabling virtual threads in MVC and using `Mono.delay` in WebFlux remove the platform-thread bottleneck at concurrency `200`, raising throughput to `482.22 req/s` and `490.52 req/s` respectively (close to the `200 / 0.4 = 500.0 req/s` concurrency-bound ceiling, with small overhead from scheduling, HTTP handling, and local load generation).
3. In both non-blocking / virtual-thread runs, `p50` (~`406–413 ms`) and `p99` (~`424–425 ms`) stay tightly clustered just above the `400 ms` sleep because up to 200 requests wait concurrently without starving worker threads.
4. Calling `Thread.sleep(400)` directly on `/blocking` stalls the Netty event-loop threads (on a 10-core machine, roughly ~10 event-loop threads are available), dropping throughput to `24.73 req/s`—right around the `~10 / 0.4 = 25.0 req/s` ceiling—while `p50` jumps to `7678.6 ms` and `p99` reaches `31119.2 ms`.
5. Moving the sleep to `Schedulers.boundedElastic()` recovers throughput to `235.42 req/s` (`p50 = 806.0 ms`, `p99 = 1617.6 ms`) instead of the full `500 req/s` because `boundedElastic` is a bounded pool (defaulting to `10 * CPU cores` threads) and queued tasks still wait for a worker thread and incur thread-pool scheduling/context-switch overhead.
