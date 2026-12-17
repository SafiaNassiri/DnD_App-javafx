import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.StringJoiner;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

public class SpellsGUIController {

    private static final String SPELLS_API_2014 = "https://www.dnd5eapi.co/api/2014/spells/";

    @FXML
    private Text spellNameText;

    @FXML
    private TextField spellSearchField;

    @FXML
    private Button findSpellButton;

    @FXML
    private Text schoolText;

    @FXML
    private Text levelText;

    @FXML
    private Text castingTimeText;

    @FXML
    private Text componentsText;

    @FXML
    private Text rangeText;

    @FXML
    private Text durationText;

    @FXML
    private Text descriptionText;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        if (spellSearchField != null) {
            spellSearchField.setOnAction(this::handleFindSpell);
        }
        fetchAndDisplaySpell("fireball");
    }

    @FXML
    private void handleFindSpell(ActionEvent event) {
        if (spellSearchField == null) {
            return;
        }
        String query = spellSearchField.getText();
        if (query == null || query.isBlank()) {
            showNotFound("Please enter a spell name (for example: fireball, acid arrow, or shield).");
            return;
        }
        fetchAndDisplaySpell(query);
    }

    private void fetchAndDisplaySpell(String rawQuery) {
        String trimmed = rawQuery.trim();
        String slug = trimmed.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");

        Platform.runLater(() -> {
            if (findSpellButton != null) {
                findSpellButton.setDisable(true);
            }
            if (spellNameText != null) {
                spellNameText.setText("Searching...");
            }
            if (descriptionText != null) {
                descriptionText.setText("Looking up \"" + trimmed + "\"...");
            }
        });

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SPELLS_API_2014 + slug))
                .GET()
                .build();

        httpClient.sendAsync(request, BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 404) {
                        Platform.runLater(() -> showNotFound(
                                "Could not find a spell matching \"" + trimmed + "\". Try another spell name."
                        ));
                        return;
                    }
                    if (response.statusCode() != 200) {
                        Platform.runLater(() -> showNotFound(
                                "API returned HTTP " + response.statusCode() + " while looking up \"" + trimmed + "\"."
                        ));
                        return;
                    }

                    Spell spell = gson.fromJson(response.body(), Spell.class);
                    Platform.runLater(() -> displaySpell(spell, trimmed));
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> showNotFound(
                            "Error fetching \"" + trimmed + "\": " + ex.getMessage()
                    ));
                    return null;
                });
    }

    private void displaySpell(Spell spell, String query) {
        if (findSpellButton != null) {
            findSpellButton.setDisable(false);
        }
        if (spell == null || spell.name == null || spell.name.isBlank()) {
            showNotFound("Could not find a spell matching \"" + query + "\". Try another spell name.");
            return;
        }

        if (spellNameText != null) {
            spellNameText.setText(spell.name);
        }
        if (schoolText != null) {
            schoolText.setText(spell.school != null && spell.school.name != null ? spell.school.name : "—");
        }
        if (levelText != null) {
            levelText.setText(spell.level == 0 ? "Cantrip (0)" : "Level " + spell.level);
        }
        if (castingTimeText != null) {
            castingTimeText.setText(nonEmptyOrDash(spell.casting_time));
        }
        if (componentsText != null) {
            componentsText.setText(formatComponents(spell.components, spell.material));
        }
        if (rangeText != null) {
            rangeText.setText(nonEmptyOrDash(spell.range));
        }
        if (durationText != null) {
            String dur = nonEmptyOrDash(spell.duration);
            if (spell.concentration && !"—".equals(dur)) {
                dur = "Concentration, " + dur;
            }
            durationText.setText(dur);
        }
        if (descriptionText != null) {
            descriptionText.setText(formatDescription(spell));
        }
    }

    private void showNotFound(String message) {
        if (findSpellButton != null) {
            findSpellButton.setDisable(false);
        }
        if (spellNameText != null) {
            spellNameText.setText("Not Found");
        }
        if (schoolText != null) {
            schoolText.setText("—");
        }
        if (levelText != null) {
            levelText.setText("—");
        }
        if (castingTimeText != null) {
            castingTimeText.setText("—");
        }
        if (componentsText != null) {
            componentsText.setText("—");
        }
        if (rangeText != null) {
            rangeText.setText("—");
        }
        if (durationText != null) {
            durationText.setText("—");
        }
        if (descriptionText != null) {
            descriptionText.setText(message);
        }
    }

    private String formatComponents(String[] components, String material) {
        if (components == null || components.length == 0) {
            return "—";
        }
        StringJoiner joiner = new StringJoiner(", ");
        for (String c : components) {
            if (c != null && !c.isBlank()) {
                joiner.add(c.trim());
            }
        }
        String base = joiner.length() > 0 ? joiner.toString() : "—";
        if (material != null && !material.isBlank()) {
            return base + " (" + material.trim() + ")";
        }
        return base;
    }

    private String formatDescription(Spell spell) {
        StringBuilder sb = new StringBuilder();
        if (spell.desc != null && spell.desc.length > 0) {
            for (int i = 0; i < spell.desc.length; i++) {
                if (spell.desc[i] != null && !spell.desc[i].isBlank()) {
                    if (sb.length() > 0) {
                        sb.append("\n\n");
                    }
                    sb.append(spell.desc[i].trim());
                }
            }
        }
        if (spell.higher_level != null && spell.higher_level.length > 0) {
            sb.append("\n\nAt Higher Levels:\n");
            for (int i = 0; i < spell.higher_level.length; i++) {
                if (spell.higher_level[i] != null && !spell.higher_level[i].isBlank()) {
                    if (i > 0) {
                        sb.append("\n\n");
                    }
                    sb.append(spell.higher_level[i].trim());
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "No description available.";
    }

    private String nonEmptyOrDash(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : "—";
    }
}