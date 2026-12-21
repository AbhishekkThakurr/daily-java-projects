# Day 39 — Mini HTTP Server

A tiny HTTP/1.1 web server built directly on Java sockets — no Spring, no framework. It accepts browser/curl connections, parses the HTTP request itself, routes the path, and writes a correctly formatted HTTP response.

## What it does

- Listens on a port (default `8080`) with `ServerSocket` and handles each client on a small thread pool, so multiple requests can be served at once
- Parses the request line (`GET /about HTTP/1.1`) and headers (reads `Host`, consumes headers up to the blank line)
- Routes:
  - `GET /` → HTML home page
  - `GET /about` → HTML about page
  - `GET /api/time` → JSON with the current server time and request number
  - any other path → `404 Not Found` page (the path is HTML-escaped before being shown)
  - any non-GET method → `405 Method Not Allowed`
- Writes proper HTTP responses: status line, `Content-Type`, `Content-Length` (in bytes, UTF-8), `Connection: close`, blank line, then the body
- Optional second argument stops the server after N requests — handy for demos and tests

## Concepts used

- Networking: `ServerSocket`, `Socket`, `accept()` blocking loop
- HTTP protocol basics: request line, headers, status codes (200 / 400 / 404 / 405), `Content-Type`, `Content-Length`
- Thread pool (`ExecutorService`) for concurrent clients, `AtomicInteger` for a thread-safe counter
- try-with-resources for sockets and streams, `BufferedReader` / `OutputStream`
- `java.time.LocalDateTime` + `DateTimeFormatter`, switch expressions, HTML escaping (basic XSS safety)

## How to run

```bash
javac MiniHttpServer.java
java MiniHttpServer            # port 8080, runs until Ctrl+C
# then open http://localhost:8080 in a browser, or:
curl http://localhost:8080/
curl http://localhost:8080/api/time
```

Custom port / stop after 3 requests (used in the sample run below):

```bash
java MiniHttpServer 8080 3
```

## Sample run

Server started with `java MiniHttpServer 8080 3`, then three `curl` requests:

```text
$ curl http://localhost:8080/
<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>Mini HTTP Server</title></head><body><h1>Hello from a Java socket!</h1><p>This page was served by <b>MiniHttpServer</b> - no framework, just ServerSocket.</p><p><a href="/about">About</a> | <a href="/api/time">Server time (JSON)</a></p></body></html>

$ curl http://localhost:8080/api/time
{"serverTime": "2026-12-21 10:07:02", "requestNumber": 2}

$ curl http://localhost:8080/nope
<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>404 Not Found</title></head><body><h1>404 - Page not found</h1><p>No route matches <b>/nope</b>.</p><p><a href="/">Back home</a></p></body></html>

HTTP status: 404
```

Server log for the same run:

```text
Mini HTTP Server listening on http://localhost:8080
Try:  /   /about   /api/time
Will stop after 3 request(s).
#1 GET /  (Host: localhost:8080)
#2 GET /api/time  (Host: localhost:8080)
#3 GET /nope  (Host: localhost:8080)
Server stopped. Requests served: 3
```
