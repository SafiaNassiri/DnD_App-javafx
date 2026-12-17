import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DnDInterface extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource("/SpellsGUI.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = getClass().getResource("SpellsGUI.fxml");
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("Could not find SpellsGUI.fxml on classpath.");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root, 860, 560);

        URL cssUrl = getClass().getResource("/style.css");
        if (cssUrl == null) {
            cssUrl = getClass().getResource("style.css");
        }
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("D&D 5e Spell Lookup");
        primaryStage.setMinWidth(740);
        primaryStage.setMinHeight(480);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}