package com.tictactoe;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    // One game per browser (identified by the X-Game-Id header), so visitors don't share a board.
    private static final Map<String, Game> games = new ConcurrentHashMap<>();
    private static final Pattern INDEX = Pattern.compile("^\\s*\\{\\s*\"index\"\\s*:\\s*(\\d{1,2})\\s*\\}\\s*$");
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9-]{1,40}");

    public static void main(String[] args) throws IOException {
        String env = System.getenv("PORT");
        int port = env != null ? Integer.parseInt(env) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", Main::serveStatic);

        server.createContext("/api/state", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) { send(exchange, 405, "{\"error\":\"Method not allowed\"}"); return; }
            send(exchange, 200, gameFor(exchange).toJson());
        });

        server.createContext("/api/move", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { send(exchange, 405, "{\"error\":\"Method not allowed\"}"); return; }
            String body = new String(exchange.getRequestBody().readNBytes(256), StandardCharsets.UTF_8);
            Matcher m = INDEX.matcher(body);
            if (!m.matches()) { send(exchange, 400, "{\"error\":\"Invalid move request\"}"); return; }
            String result = gameFor(exchange).makeMove(Integer.parseInt(m.group(1)));
            send(exchange, result.startsWith("{\"error\"") ? 400 : 200, result);
        });

        // POST /api/reset?mode=ai  -> play vs computer; any other mode -> two players
        server.createContext("/api/reset", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { send(exchange, 405, "{\"error\":\"Method not allowed\"}"); return; }
            Game game = gameFor(exchange);
            String query = exchange.getRequestURI().getQuery();
            game.reset(query != null && query.contains("mode=ai"));
            send(exchange, 200, game.toJson());
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Tic Tac Toe is running at http://localhost:" + port);
    }

    private static Game gameFor(HttpExchange exchange) {
        String id = exchange.getRequestHeaders().getFirst("X-Game-Id");
        if (id == null || !ID.matcher(id).matches()) id = "default";
        if (games.size() > 1000) games.clear(); // simple memory cap
        return games.computeIfAbsent(id, k -> new Game());
    }

    private static void serveStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        // Only allow simple file names like /style.css (blocks "..", sub-paths and directory listings).
        if (!path.matches("/[A-Za-z0-9_-]+\\.[A-Za-z0-9]+")) { send(exchange, 404, "{\"error\":\"Not found\"}"); return; }

        try (InputStream resource = Main.class.getClassLoader().getResourceAsStream("public" + path)) {
            if (resource == null) { send(exchange, 404, "{\"error\":\"Not found\"}"); return; }
            byte[] bytes = resource.readAllBytes();
            String type = path.endsWith(".css") ? "text/css; charset=UTF-8"
                    : path.endsWith(".js") ? "application/javascript; charset=UTF-8"
                    : "text/html; charset=UTF-8";
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        }
    }

    private static void send(HttpExchange exchange, int status, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
