package recipe.book.util;

import java.io.IOException;
import java.net.URL;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Shared JavaFX UI helper for scene navigation, alert dialogs, and text formatting.
 */
public final class UIHelper {

    private UIHelper() {
        // Utility class; prevent instantiation.
    }

    /**
     * Loads an FXML view, replaces the current window's scene, and returns the
     * loaded controller instance.
     *
     * @param event    the triggering JavaFX event whose source belongs to the active stage
     * @param fxmlPath classpath path to the FXML file (e.g. {@code "/recipe/book/login.fxml"})
     * @param title    window title to set on the stage
     * @param <T>      expected controller type
     * @return the controller created by {@link FXMLLoader}
     * @throws IOException if the FXML resource cannot be found or loaded
     */
    public static <T> T switchScene(Event event, String fxmlPath, String title) throws IOException {
        Node source = (Node) event.getSource();
        return switchScene(source, fxmlPath, title);
    }

    /**
     * Loads an FXML view, replaces the stage scene associated with {@code sourceNode},
     * and returns the loaded controller instance.
     *
     * @param sourceNode any node currently attached to the target {@link Stage}
     * @param fxmlPath   classpath path to the FXML file
     * @param title      window title to set on the stage
     * @param <T>        expected controller type
     * @return the controller created by {@link FXMLLoader}
     * @throws IOException if the FXML resource cannot be found or loaded
     */
    public static <T> T switchScene(Node sourceNode, String fxmlPath, String title) throws IOException {
        URL resource = UIHelper.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("FXML resource not found: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(resource);
        Parent root = loader.load();
        Stage stage = (Stage) sourceNode.getScene().getWindow();
        stage.setScene(new Scene(root));
        if (title != null && !title.isEmpty()) {
            stage.setTitle(title);
        }
        stage.show();
        return loader.getController();
    }

    /**
     * Displays a modal JavaFX alert dialog with no header text.
     *
     * @param type    the alert severity type
     * @param title   dialog window title
     * @param message body text shown to the user
     */
    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Truncates text to {@code maxLength} characters, appending an ellipsis if truncated.
     *
     * @param text      input text (may be {@code null})
     * @param maxLength maximum length before truncation
     * @return shortened string, or an empty string if {@code text} is {@code null}
     */
    public static String shorten(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
