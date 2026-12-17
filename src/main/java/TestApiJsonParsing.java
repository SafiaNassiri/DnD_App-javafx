import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

public class TestApiJsonParsing {

    private static final String SPELLS_API_2014 = "https://www.dnd5eapi.co/api/2014/spells/";

    public static void main(String[] args) {
        String query = "Acid Arrow";
        String slug = query.trim().replaceAll("\\s+", "-").toLowerCase();

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SPELLS_API_2014 + slug))
                .GET()
                .build();

        TestApiJsonParsing runner = new TestApiJsonParsing();

        client.sendAsync(request, BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
                    }
                    return response.body();
                })
                .thenAccept(runner::processSpellData)
                .join();
    }

    protected void processSpellData(String data) {
        System.out.println(data);

        Gson gson = new Gson();
        Spell s = gson.fromJson(data, Spell.class);
        if (s != null) {
            System.out.println("Parsed Spell: " + s.name + " (Level " + s.level + ")");
        }
    }
}