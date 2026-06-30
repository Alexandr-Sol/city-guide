package ru.ssau.city_guide.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

@Component
@ConditionalOnProperty(name = "cli.enabled", havingValue = "true")
public class CliRunner implements CommandLineRunner {

    private final String API_URL = "http://localhost:8080/api/v1/sights";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void run(String... args) {
        System.out.println("=== City Guide CLI (Интегрированный) ===");
        System.out.println("Сервер запущен. CLI готов к работе.");

        // Запускаем CLI в отдельном потоке, чтобы не блокировать завершение инициализации Spring Boot
        new Thread(() -> {
            try {
                // Небольшая задержка, чтобы логи запуска Spring Boot не перебили меню
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {}

            while (true) {
                System.out.println("\nВыберите действие:");
                System.out.println("1. Найти достопримечательности в радиусе");
                System.out.println("2. Посмотреть детали места");
                System.out.println("3. Посмотреть отзывы о месте");
                System.out.println("4. Поставить оценку");
                System.out.println("5. Написать отзыв");
                System.out.println("0. Выход");
                System.out.print("> ");

                if (!scanner.hasNextLine()) break;
                String choice = scanner.nextLine();

                try {
                    switch (choice) {
                        case "1" -> searchSights();
                        case "2" -> getSightDetails();
                        case "3" -> getSightReviews();
                        case "4" -> addRating();
                        case "5" -> addReview();
                        case "0" -> {
                            System.out.println("Выход из CLI...");
                            System.exit(0); // Завершаем и сервер, так как вышли из меню
                        }
                        default -> System.out.println("Неверный ввод!");
                    }
                } catch (Exception e) {
                    System.out.println("Ошибка при выполнении запроса: " + e.getMessage());
                }
            }
        }).start();
    }

    private void searchSights() throws Exception {
        System.out.println("\nОпределяем ваши координаты (по IP)...");
        
        String lat = "53.2"; // Резервные значения
        String lon = "50.1";
        try {
            HttpRequest geoRequest = HttpRequest.newBuilder().uri(URI.create("http://ip-api.com/json")).GET().build();
            HttpResponse<String> geoResponse = client.send(geoRequest, HttpResponse.BodyHandlers.ofString());
            JsonNode geoNode = mapper.readTree(geoResponse.body());
            if ("success".equals(geoNode.get("status").asText())) {
                lat = geoNode.get("lat").asText();
                lon = geoNode.get("lon").asText();
                System.out.println("Ваши координаты: Широта " + lat + ", Долгота " + lon + " (" + geoNode.get("city").asText() + ")");
            } else {
                System.out.println("Не удалось определить координаты автоматически, используются тестовые.");
            }
        } catch (Exception e) {
            System.out.println("Ошибка сети при определении координат, используются тестовые.");
        }

        System.out.print("Введите радиус в км (например, 10): ");
        String radius = scanner.nextLine().trim();
        
        System.out.print("Категория (оставьте пустым для пропуска): ");
        String category = scanner.nextLine().trim();
        
        System.out.print("Минимальный рейтинг (оставьте пустым для пропуска): ");
        String minRating = scanner.nextLine().trim();

        StringBuilder url = new StringBuilder(API_URL + "?lat=" + lat + "&lon=" + lon + "&radius=" + radius);
        if (!category.isBlank()) {
            url.append("&category=").append(java.net.URLEncoder.encode(category, java.nio.charset.StandardCharsets.UTF_8));
        }
        if (!minRating.isBlank()) {
            url.append("&minRating=").append(minRating);
        }

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url.toString())).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode nodes = mapper.readTree(response.body());
            System.out.println("\nРезультаты поиска:");
            if (nodes.isEmpty()) {
                System.out.println("Ничего не найдено.");
            } else {
                for (JsonNode node : nodes) {
                    System.out.printf("[%s] %s (%s) - %.2f км. Рейтинг: %s%n",
                            node.get("id").asText(),
                            node.get("name").asText(),
                            node.get("category").asText(),
                            node.has("distance") ? node.get("distance").asDouble() : 0.0,
                            node.get("averageRating").asText());
                }
            }
        } else {
            System.out.println("Ошибка: " + response.statusCode());
        }
    }

    private void getSightDetails() throws Exception {
        System.out.print("Введите ID места: ");
        String id = scanner.nextLine().trim();
        
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(API_URL + "/" + id)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode node = mapper.readTree(response.body());
            System.out.println("\n--- Детали ---");
            System.out.println("Название: " + node.get("name").asText());
            System.out.println("Категория: " + node.get("category").asText());
            System.out.println("Координаты: " + node.get("latitude").asText() + ", " + node.get("longitude").asText());
            System.out.println("Средняя оценка: " + node.get("averageRating").asText());
            System.out.println("Количество отзывов: " + node.get("reviewsCount").asText());
        } else {
            System.out.println("Место не найдено (404)");
        }
    }

    private void getSightReviews() throws Exception {
        System.out.print("Введите ID места: ");
        String id = scanner.nextLine().trim();
        
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(API_URL + "/" + id + "/reviews")).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JsonNode nodes = mapper.readTree(response.body());
            System.out.println("\n--- Отзывы ---");
            if (nodes.isEmpty()) System.out.println("Отзывов пока нет.");
            for (JsonNode node : nodes) {
                System.out.printf("Оценка: %s | Текст: %s | Дата: %s%n",
                        node.get("rating").asText(),
                        node.hasNonNull("text") ? node.get("text").asText() : "<без текста>",
                        node.get("createdAt").asText());
            }
        } else {
            System.out.println("Место не найдено (404)");
        }
    }

    private void addRating() throws Exception {
        System.out.print("Введите ID места: ");
        String id = scanner.nextLine().trim();
        System.out.print("Введите оценку (1-5): ");
        String rating = scanner.nextLine().trim();
        
        String json = "{\"rating\":" + rating + "}";
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id + "/ratings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
                
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 201) {
            System.out.println("Оценка успешно добавлена!");
        } else {
            System.out.println("Ошибка добавления (статус " + response.statusCode() + ")");
        }
    }

    private void addReview() throws Exception {
        System.out.print("Введите ID места: ");
        String id = scanner.nextLine().trim();
        System.out.print("Введите оценку (1-5): ");
        String rating = scanner.nextLine().trim();
        System.out.print("Введите текст отзыва: ");
        String text = scanner.nextLine().trim();
        
        String json = "{\"rating\":" + rating + ", \"text\":\"" + text + "\"}";
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id + "/reviews"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
                
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 201) {
            System.out.println("Отзыв успешно добавлен!");
        } else {
            System.out.println("Ошибка добавления (статус " + response.statusCode() + ")");
        }
    }
}
