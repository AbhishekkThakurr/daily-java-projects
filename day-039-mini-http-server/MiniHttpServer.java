import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Day 39 - Mini HTTP Server
 *
 * A tiny HTTP/1.1 server built directly on Java sockets - no web framework.
 * It parses the request line and headers itself, routes a few paths, and
 * writes a correctly formatted HTTP response back to the client.
 *
 * Routes:
 *   GET /          -> HTML home page
 *   GET /about     -> HTML about page
 *   GET /api/time  -> JSON with the current server time
 *   anything else  -> 404 page
 *   non-GET        -> 405 Method Not Allowed
 *
 * Usage:
 *   java MiniHttpServer              (port 8080, runs until Ctrl+C)
 *   java MiniHttpServer 9090         (custom port)
 *   java MiniHttpServer 8080 3       (stop after serving 3 requests - handy for demos/tests)
 */
public class MiniHttpServer {

    private static final int DEFAULT_PORT = 8080;
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        int maxRequests = 0; // 0 = serve forever

        try {
            if (args.length >= 1) {
                port = Integer.parseInt(args[0]);
            }
            if (args.length >= 2) {
                maxRequests = Integer.parseInt(args[1]);
            }
        } catch (NumberFormatException e) {
            System.out.println("Usage: java MiniHttpServer [port] [maxRequests]");
            return;
        }

        if (port < 1 || port > 65535) {
            System.out.println("Port must be between 1 and 65535.");
            return;
        }

        AtomicInteger served = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(4);

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Mini HTTP Server listening on http://localhost:" + port);
            System.out.println("Try:  /   /about   /api/time");
            if (maxRequests > 0) {
                System.out.println("Will stop after " + maxRequests + " request(s).");
            } else {
                System.out.println("Press Ctrl+C to stop.");
            }

            while (maxRequests == 0 || served.get() < maxRequests) {
                Socket client = server.accept(); // blocks until a browser/curl connects
                int requestNumber = served.incrementAndGet();
                pool.submit(() -> handle(client, requestNumber));
                if (maxRequests > 0 && served.get() >= maxRequests) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
            try {
                pool.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Server stopped. Requests served: " + served.get());
    }

    /** Handles one client connection: read request, route it, write response. */
    private static void handle(Socket client, int requestNumber) {
        try (client;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = client.getOutputStream()) {

            String requestLine = in.readLine(); // e.g. "GET /about HTTP/1.1"
            if (requestLine == null || requestLine.isBlank()) {
                return;
            }

            // Consume the headers (we only need Host, but must read to the blank line).
            String host = "-";
            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) {
                if (header.toLowerCase().startsWith("host:")) {
                    host = header.substring(5).trim();
                }
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2) {
                send(out, 400, "Bad Request", "text/plain", "Malformed request line.\n");
                return;
            }
            String method = parts[0];
            String path = parts[1].split("\\?")[0]; // drop any ?query=string

            System.out.println("#" + requestNumber + " " + method + " " + path
                    + "  (Host: " + host + ")");

            if (!method.equals("GET")) {
                send(out, 405, "Method Not Allowed", "text/plain",
                        "Only GET is supported by this mini server.\n");
                return;
            }

            switch (path) {
                case "/" -> send(out, 200, "OK", "text/html", htmlPage(
                        "Mini HTTP Server",
                        "<h1>Hello from a Java socket!</h1>"
                                + "<p>This page was served by <b>MiniHttpServer</b> - "
                                + "no framework, just ServerSocket.</p>"
                                + "<p><a href=\"/about\">About</a> | "
                                + "<a href=\"/api/time\">Server time (JSON)</a></p>"));
                case "/about" -> send(out, 200, "OK", "text/html", htmlPage(
                        "About",
                        "<h1>About</h1>"
                                + "<p>Day 39 of daily-java-projects: a tiny HTTP/1.1 "
                                + "server that parses requests and routes paths itself.</p>"
                                + "<p><a href=\"/\">Back home</a></p>"));
                case "/api/time" -> send(out, 200, "OK", "application/json",
                        "{\"serverTime\": \"" + LocalDateTime.now().format(TIME_FORMAT)
                                + "\", \"requestNumber\": " + requestNumber + "}\n");
                default -> send(out, 404, "Not Found", "text/html", htmlPage(
                        "404 Not Found",
                        "<h1>404 - Page not found</h1>"
                                + "<p>No route matches <b>" + escapeHtml(path) + "</b>.</p>"
                                + "<p><a href=\"/\">Back home</a></p>"));
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    /** Writes a complete HTTP/1.1 response: status line, headers, blank line, body. */
    private static void send(OutputStream out, int status, String reason,
                             String contentType, String body) throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + status + " " + reason + "\r\n"
                + "Content-Type: " + contentType + "; charset=utf-8\r\n"
                + "Content-Length: " + bodyBytes.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }

    private static String htmlPage(String title, String bodyHtml) {
        return "<!DOCTYPE html>\n<html><head><meta charset=\"utf-8\">"
                + "<title>" + title + "</title></head><body>"
                + bodyHtml + "</body></html>\n";
    }

    /** Escapes user-supplied text before putting it into HTML (basic XSS safety). */
    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
}
