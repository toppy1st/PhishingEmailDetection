import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public class PhishingServer {

    public static void main(String[] args) throws IOException {

        System.out.println("Training model...");

        Milestone2Demo.Model model =
            new Milestone2Demo.Model(
                PhishingDetector.loadCSV("data/train.csv")
            );

        HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 8080), 0);

        server.createContext("/analyze", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String email = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
            );

            String[] words = Milestone2Demo.tokens(email);

            Milestone2Demo.Scores scores = model.scores(words);

            boolean bayes = scores.phishing() > scores.legitimate();

            boolean keyword =
                Milestone2Demo.keywordPhishing(words);

            // Calculate model confidence from log scores
            double difference = Math.abs(
                scores.phishing() - scores.legitimate()
            );

            double confidence =
                100.0 / (1.0 + Math.exp(-difference));

            String json = String.format(
                java.util.Locale.US,
                "{\"bayes\":\"%s\",\"keyword\":\"%s\",\"words\":%d,\"confidence\":%.2f}",
                Milestone2Demo.label(bayes),
                Milestone2Demo.label(keyword),
                words.length,
                confidence
            );

            send(exchange, json.getBytes(StandardCharsets.UTF_8),
                 "application/json");
        });

        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            String file;
            String type;

            switch (path) {
                case "/":
                case "/index.html":
                    file = "web/index.html";
                    type = "text/html";
                    break;

                case "/style.css":
                    file = "web/style.css";
                    type = "text/css";
                    break;

                case "/script.js":
                    file = "web/script.js";
                    type = "application/javascript";
                    break;

                default:
                    exchange.sendResponseHeaders(404, -1);
                    exchange.close();
                    return;
            }

            if (!Files.exists(Path.of(file))) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            send(exchange, Files.readAllBytes(Path.of(file)), type);
        });

        server.start();

        System.out.println("Model trained successfully!");
        System.out.println("Server running at:");
        System.out.println("http://localhost:8080");
    }

    static void send(HttpExchange exchange,
                     byte[] response, String type)
            throws IOException {

        exchange.getResponseHeaders().set(
            "Content-Type", type + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(response);
        }
    }
}