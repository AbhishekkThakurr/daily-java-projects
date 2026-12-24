# Day 42 - In-Memory Pub/Sub Message Broker

A small publish/subscribe broker that lives entirely in memory. Publishers
send a message to a named topic (like `orders` or `payments`) without knowing
who is listening, and the broker delivers it to every subscriber of that
topic. This is the same idea behind Kafka topics, Redis Pub/Sub and event
systems in bigger applications, kept small enough to read in one file.

## What it does

- Subscribe a named listener to any topic (topics are created on first use).
- Publish a message to a topic; every current subscriber receives it, and the
  broker reports how many subscribers it was delivered to.
- Unsubscribe a listener so it stops receiving new messages.
- Replay a topic's history to a late subscriber, so it can catch up on
  messages published before it joined.
- Show all topics with their subscribers, message counts and how many
  messages each subscriber has received.
- Every message gets a global, increasing sequence number, so delivery order
  is always visible.

## Concepts used

- Publish/subscribe pattern and decoupled publishers/subscribers
- `@FunctionalInterface` with lambda subscribers
- `record` for an immutable `Message`
- `HashMap` of topic -> subscriber list, and topic -> message history
- `computeIfAbsent`, `getOrDefault`, `removeIf`
- Defensive copying of the subscriber list before delivery, so a handler may
  safely unsubscribe itself while a message is being delivered
- Switch expressions and input validation

## How to run

```bash
javac PubSubBroker.java
java PubSubBroker
```

Then use the menu: subscribe listeners first, publish messages, and try the
replay option with a brand-new subscriber name to see history catch-up.

## Sample run

(Menu shown before every choice is omitted below; inputs were: subscribe
`EmailService` and `SmsService` to `orders`, subscribe `EmailService` to
`payments`, publish to both topics, replay `orders` to a new
`AnalyticsService`, unsubscribe `SmsService`, publish again, then show
topics.)

```text
=== In-Memory Pub/Sub Message Broker ===
Publishers send to a topic; every subscriber of that topic gets it.

EmailService subscribed to 'orders'.
SmsService subscribed to 'orders'.
EmailService subscribed to 'payments'.
  [EmailService] #1 orders: Order #101 placed
  [SmsService] #1 orders: Order #101 placed
Delivered to 2 subscriber(s).
  [EmailService] #2 payments: Payment of Rs 499 received
Delivered to 1 subscriber(s).
AnalyticsService subscribed to 'orders'.
  [AnalyticsService] #1 orders: Order #101 placed
Replayed 1 past message(s) to AnalyticsService.
SmsService unsubscribed from 'orders'.
  [EmailService] #3 orders: Order #102 placed
  [AnalyticsService] #3 orders: Order #102 placed
Delivered to 2 subscriber(s).
Topic 'payments': 1 subscriber(s), 1 message(s) published
  - EmailService (received 1)
Topic 'orders': 2 subscriber(s), 2 message(s) published
  - EmailService (received 2)
  - AnalyticsService (received 2)
Broker stopped. Bye!
```
