package recipe.book.util;

import java.io.IOException;
import java.net.URL;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Shared JavaFX UI helper for scene navigation, toast notifications,
 * button micro-interactions, alert dialogs, and text formatting.
 */
public final class UIHelper {

    public static final double WINDOW_WIDTH = 1170.0;
    public static final double WINDOW_HEIGHT = 700.0;
    private static final double MIN_WINDOW_WIDTH = 1030.0;
    private static final double MIN_WINDOW_HEIGHT = 640.0;
    private static final String THEME_CSS = "/recipe/book/app-theme.css";

    private static final double SCENE_FADE_MS = 220.0;
    private static final double TOAST_FADE_MS = 200.0;
    private static final double TOAST_HOLD_SECONDS = 2.0;

    private UIHelper() {
        // Utility class; prevent instantiation.
    }

    /**
     * Applies uniform minimum dimensions and centers the primary stage.
     *
     * @param stage the application stage to configure
     */
    public static void configureStage(Stage stage) {
        stage.setMinWidth(MIN_WINDOW_WIDTH);
        stage.setMinHeight(MIN_WINDOW_HEIGHT);
        stage.centerOnScreen();
    }

    /**
     * Attaches the shared {@code app-theme.css} stylesheet to a scene if not already present.
     *
     * @param scene the scene to style
     */
    public static void applyTheme(Scene scene) {
        URL themeUrl = UIHelper.class.getResource(THEME_CSS);
        if (themeUrl != null) {
            String externalForm = themeUrl.toExternalForm();
            if (!scene.getStylesheets().contains(externalForm)) {
                scene.getStylesheets().add(externalForm);
            }
        }
    }

    /**
     * Loads an FXML view, replaces the current window's scene with a smooth fade-in,
     * and returns the loaded controller instance.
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
     * Loads an FXML view, replaces the stage scene associated with {@code sourceNode}
     * with a smooth fade-in transition, and returns the loaded controller instance.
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

        // Preserve the current window dimensions so switching views never jumps or resizes.
        double width = sourceNode.getScene().getWidth() > 0 ? sourceNode.getScene().getWidth() : WINDOW_WIDTH;
        double height = sourceNode.getScene().getHeight() > 0 ? sourceNode.getScene().getHeight() : WINDOW_HEIGHT;

        root.setOpacity(0.0);
        boostScrollSpeed(root);
        Scene newScene = new Scene(root, width, height);
        applyTheme(newScene);
        stage.setScene(newScene);
        if (title != null && !title.isEmpty()) {
            stage.setTitle(title);
        }
        stage.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(SCENE_FADE_MS), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        return loader.getController();
    }

    /**
     * Displays a non-blocking toast notification at the bottom-center of the stage.
     *
     * @param sourceNode any node attached to the active stage
     * @param message    short notification text to display
     */
    public static void showToast(Node sourceNode, String message) {
        showToast(sourceNode, message, false);
    }

    /**
     * Displays a non-blocking toast notification at the bottom-center of the stage.
     *
     * @param sourceNode any node attached to the active stage
     * @param message    short notification text to display
     * @param isError    true to style the toast as an error banner, false for success/info
     */
    public static void showToast(Node sourceNode, String message, boolean isError) {
        if (sourceNode == null || sourceNode.getScene() == null || sourceNode.getScene().getWindow() == null) {
            return;
        }
        Stage stage = (Stage) sourceNode.getScene().getWindow();

        Label toastLabel = new Label(message);
        String bgColor = isError ? "#C0392B" : "#2C1810";
        toastLabel.setStyle(
                "-fx-background-color: " + bgColor + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 20;"
                + "-fx-background-radius: 20;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.28), 10, 0, 0, 3);"
        );
        toastLabel.setOpacity(0.0);

        Popup popup = new Popup();
        popup.setAutoFix(true);
        popup.setAutoHide(true);
        popup.getContent().add(toastLabel);
        popup.show(stage);

        // Position bottom-center relative to the stage after layout calculates width.
        double x = stage.getX() + (stage.getWidth() - toastLabel.getWidth()) / 2.0;
        double y = stage.getY() + stage.getHeight() - 75.0;
        popup.setX(x);
        popup.setY(y);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(TOAST_FADE_MS), toastLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        PauseTransition hold = new PauseTransition(Duration.seconds(TOAST_HOLD_SECONDS));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(TOAST_FADE_MS), toastLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition sequence = new SequentialTransition(fadeIn, hold, fadeOut);
        sequence.setOnFinished(e -> popup.hide());
        sequence.play();
    }

    /**
     * Adds subtle press/release scale micro-interaction and hand cursor to a button.
     *
     * @param button the button to enhance
     */
    public static void applyButtonFeedback(Button button) {
        button.setCursor(Cursor.HAND);
        button.setOnMousePressed(e -> animateScale(button, 0.95, 80));
        button.setOnMouseReleased(e -> animateScale(button, 1.0, 100));
        button.setOnMouseExited(e -> animateScale(button, 1.0, 100));
    }

    private static void animateScale(Node node, double targetScale, double durationMs) {
        ScaleTransition st = new ScaleTransition(Duration.millis(durationMs), node);
        st.setToX(targetScale);
        st.setToY(targetScale);
        st.play();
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
     * Creates a styled empty-state placeholder box for views with no matching items.
     *
     * @param title    primary heading text
     * @param subtitle secondary guidance text
     * @return a centered {@link VBox} ready to be placed inside a container
     */
    public static VBox createEmptyState(String title, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2C1810;");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6E5B4F;");

        VBox box = new VBox(6, titleLabel, subtitleLabel);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(28, 36, 28, 36));
        box.setStyle(
                "-fx-background-color: #FFFFFF;"
                + "-fx-border-color: #DFD3C6;"
                + "-fx-border-style: dashed;"
                + "-fx-border-radius: 12;"
                + "-fx-background-radius: 12;"
        );
        return box;
    }

    /**
     * Boosts mouse-wheel scroll speed on all {@link ScrollPane} descendants of {@code root}
     * to overcome JavaFX's slow default desktop scroll increment.
     *
     * @param root root node whose subtree should be enhanced
     */
    public static void boostScrollSpeed(Node root) {
        if (root == null) {
            return;
        }
        for (Node node : root.lookupAll(".scroll-pane")) {
            if (node instanceof ScrollPane scrollPane) {
                enableFastScroll(scrollPane);
            }
        }
        if (root instanceof ScrollPane scrollPane) {
            enableFastScroll(scrollPane);
        }
    }

    private static void enableFastScroll(ScrollPane scrollPane) {
        scrollPane.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() == 0 || scrollPane.getContent() == null) {
                return;
            }
            double contentHeight = scrollPane.getContent().getBoundsInLocal().getHeight();
            double viewportHeight = scrollPane.getViewportBounds().getHeight();
            double scrollableHeight = contentHeight - viewportHeight;
            if (scrollableHeight <= 0) {
                return;
            }
            // Multiply default wheel delta for responsive vertical scrolling.
            double delta = (event.getDeltaY() * 3.5) / scrollableHeight;
            double next = Math.max(0.0, Math.min(1.0, scrollPane.getVvalue() - delta));
            scrollPane.setVvalue(next);
            event.consume();
        });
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
