import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

public class HotelManagementSystem {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8080;
    private static final Path PAGE_PATH = Path.of("web", "index.html");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(HOST, PORT), 0);
        server.createContext("/", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            if (!"/".equals(exchange.getRequestURI().getPath())
                    && !"/index.html".equals(exchange.getRequestURI().getPath())) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            byte[] page = Files.readAllBytes(PAGE_PATH);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, page.length);
            try (var response = exchange.getResponseBody()) {
                response.write(page);
            }
        });
        server.start();
        System.out.println("Сайт запущен: http://localhost:" + PORT);
        System.out.println("Для остановки нажмите Ctrl+C.");
    }
}
