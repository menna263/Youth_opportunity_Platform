package youth;
import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

/** Calls Google's pretrained Gemini model. */
public class ExternalAIService implements AIService {
    private final String apiKey, endpoint;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public ExternalAIService(String apiKey, String model) {
        this.apiKey = apiKey;
        endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
    }
    private HttpResponse<String> sendWithRetry(HttpRequest request) throws Exception {
        for (int attempt = 1; ; attempt++) {
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 503 || attempt == 3) return response;
            } catch (HttpTimeoutException e) {
                if (attempt == 3) throw e;
            }
            Thread.sleep(2000L * attempt);
        }
    }
    private String ask(String prompt) throws Exception {
        JsonObject part = new JsonObject(); part.addProperty("text", prompt);
        JsonArray parts = new JsonArray(); parts.add(part);
        JsonObject content = new JsonObject(); content.add("parts", parts);
        JsonArray contents = new JsonArray(); contents.add(content);
        JsonObject body = new JsonObject(); body.add("contents", contents);

        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(60))
            .header("Content-Type", "application/json").header("x-goog-api-key", apiKey)
            .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        HttpResponse<String> response = sendWithRetry(request);
        if (response.statusCode() != 200) throw new IllegalStateException("AI error " + response.statusCode());

        StringBuilder out = new StringBuilder();
        for (JsonElement p : JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("candidates")
                .get(0).getAsJsonObject().getAsJsonObject("content").getAsJsonArray("parts"))
            if (p.getAsJsonObject().has("text")) out.append(p.getAsJsonObject().get("text").getAsString());
        return out.toString().trim();
    }
    public List<Opportunity> recommend(Applicant a, List<Opportunity> open) throws Exception {
        StringBuilder list = new StringBuilder();
        for (Opportunity o : open)
            list.append(o.getId()).append(" | ").append(o.getTitle()).append(" | ").append(o.getSkills()).append('\n');
        String reply = ask("Applicant skills: " + a.getSkills() + "\nEducation: " + a.getEducation()
            + "\nOpportunities (id | title | skills):\n" + list
            + "Reply with only the ids of up to 5 suitable ones, best first, comma-separated.");
        List<Opportunity> result = open.stream().filter(o -> reply.contains(o.getId()))
            .sorted(Comparator.comparingInt((Opportunity o) -> reply.indexOf(o.getId()))).toList();
        if (result.isEmpty()) throw new IllegalStateException("AI returned no matches");
        return result;
    }
    public String improveCvText(String cv) throws Exception {
        return ask("Improve this CV description for a young applicant. Do not invent facts. "
            + "Reply with only the improved text, plain, under 100 words:\n" + cv);
    }
}
