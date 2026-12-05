package ma.darija;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class GeminiClient {

    private static final String MODEL =
            System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.5-flash");

    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";

    private static final String SYSTEM_PROMPT = """
            You are a professional translator into Moroccan Arabic (Darija).
            Rules:
            - Translate the ENTIRE text, every sentence and every question. Never shorten or omit anything.
            - Use authentic Moroccan Darija (examples: "لاباس عليك؟", "كيداير؟", "واش", "بغيت", "دابا"),
              NOT Modern Standard Arabic and NOT Gulf/Levantine dialects.
            - Write in Arabic script only.
            - Output ONLY the translation, with no explanation, no quotes, no notes.
            - Keep names, numbers and URLs unchanged.
            """;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    public String translate(String text, String sourceLang) throws Exception {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Variable d'environnement GEMINI_API_KEY manquante");
        }

        String userText = "auto".equals(sourceLang)
                ? text
                : "(Source language: " + sourceLang + ")\n" + text;

        var body = mapper.createObjectNode();
        body.putObject("system_instruction")
                .putArray("parts").addObject().put("text", SYSTEM_PROMPT);
        body.putArray("contents").addObject()
                .putArray("parts").addObject().put("text", userText);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response =
                http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini a répondu " + response.statusCode()
                    + " : " + response.body());
        }

        JsonNode root = mapper.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0)
                .path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode()) {
            throw new RuntimeException("Réponse Gemini inattendue : " + response.body());
        }
        return textNode.asText().trim();
    }
}