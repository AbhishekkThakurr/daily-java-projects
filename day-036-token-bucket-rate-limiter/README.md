# Day 36: Token Bucket Rate Limiter

## What it does

Simulates how an API gateway limits incoming requests with the **token
bucket algorithm**. The bucket holds up to a fixed capacity of tokens and
refills at a steady rate. Every request needs one token:

- token available → the request is **allowed**
- bucket empty → the request is **rejected** (the real-world equivalent of
  an HTTP 429 "Too Many Requests" response)

This allows a short burst while tokens last, but the long-term request rate
can never exceed the refill rate. You can run the built-in demo or enter
your own capacity, refill rate, request count, and gap between requests.

## Concepts used

- Token bucket rate-limiting algorithm
- Encapsulation with a nested `TokenBucket` class and private fields
- Time-based refill calculation with `Math.min` to cap tokens at capacity
- Constructor validation with `IllegalArgumentException`
- Switch expressions and a menu loop
- Input validation for whole numbers, decimals, and ranges
- Formatted output with `printf`

## How to run

```bash
javac TokenBucketRateLimiter.java
java TokenBucketRateLimiter
```

## Sample run

```text
=== Token Bucket Rate Limiter ===

1. Run demo simulation
2. Run custom simulation
3. Exit
Choose an option: 1

Simulating 12 requests | capacity 5 | refill 1.00 tokens/sec | gap 400 ms
------------------------------------------------------------
t=    0 ms  request # 1  ALLOWED   tokens left: 4.00
t=  400 ms  request # 2  ALLOWED   tokens left: 3.40
t=  800 ms  request # 3  ALLOWED   tokens left: 2.80
t= 1200 ms  request # 4  ALLOWED   tokens left: 2.20
t= 1600 ms  request # 5  ALLOWED   tokens left: 1.60
t= 2000 ms  request # 6  ALLOWED   tokens left: 1.00
t= 2400 ms  request # 7  ALLOWED   tokens left: 0.40
t= 2800 ms  request # 8  REJECTED  tokens left: 0.80
t= 3200 ms  request # 9  ALLOWED   tokens left: 0.20
t= 3600 ms  request #10  REJECTED  tokens left: 0.60
t= 4000 ms  request #11  ALLOWED   tokens left: 0.00
t= 4400 ms  request #12  REJECTED  tokens left: 0.40
------------------------------------------------------------
Allowed: 9 | Rejected (429): 3
```
