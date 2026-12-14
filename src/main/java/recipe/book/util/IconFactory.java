package recipe.book.util;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Factory for crisp vector SVG icons used in sidebar navigation, buttons, and cards.
 */
public final class IconFactory {

    private static final String BOOK_PATH =
            "M4 19.5A2.5 2.5 0 0 1 6.5 17H20M4 19.5A2.5 2.5 0 0 0 6.5 22H20V2H6.5A2.5 2.5 0 0 0 4 4.5v15z";
    private static final String PLUS_CIRCLE_PATH =
            "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm0 5v10m-5-5h10";
    private static final String COMPASS_PATH =
            "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm4.24 5.76-2.12 6.36-6.36 2.12 2.12-6.36 6.36-2.12z";
    private static final String BOOKMARK_PATH =
            "M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z";
    private static final String LOGOUT_PATH =
            "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4m7 14 5-5-5-5m5 5H9";
    private static final String LOGIN_PATH =
            "M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4m-5-4 5-5-5-5m5 5H3";
    private static final String SEARCH_PATH =
            "M11 3a8 8 0 1 0 0 16 8 8 0 0 0 0-16zm10 18-4.35-4.35";
    private static final String HEART_PATH =
            "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 "
            + "2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09 "
            + "C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5 "
            + "c0 3.78-3.4 6.86-8.55 11.54L12 21.35z";

    private IconFactory() {
        // Utility class; prevent instantiation.
    }

    public static Node book(String hexColor, double size) {
        return createStrokedIcon(BOOK_PATH, hexColor, size);
    }

    public static Node plusCircle(String hexColor, double size) {
        return createStrokedIcon(PLUS_CIRCLE_PATH, hexColor, size);
    }

    public static Node compass(String hexColor, double size) {
        return createStrokedIcon(COMPASS_PATH, hexColor, size);
    }

    public static Node bookmark(String hexColor, double size) {
        return createStrokedIcon(BOOKMARK_PATH, hexColor, size);
    }

    public static Node logOut(String hexColor, double size) {
        return createStrokedIcon(LOGOUT_PATH, hexColor, size);
    }

    public static Node logIn(String hexColor, double size) {
        return createStrokedIcon(LOGIN_PATH, hexColor, size);
    }

    public static Node search(String hexColor, double size) {
        return createStrokedIcon(SEARCH_PATH, hexColor, size);
    }

    /**
     * Creates a filled or outlined heart vector icon.
     *
     * @param filled true for solid white heart, false for crimson outlined heart
     * @return an {@link SVGPath} graphic
     */
    public static SVGPath heart(boolean filled) {
        SVGPath heart = new SVGPath();
        heart.setContent(HEART_PATH);
        heart.setScaleX(0.62);
        heart.setScaleY(0.62);
        if (filled) {
            heart.setFill(Color.WHITE);
            heart.setStroke(Color.WHITE);
        } else {
            heart.setFill(Color.TRANSPARENT);
            heart.setStroke(Color.web("#E11D48"));
            heart.setStrokeWidth(2.0);
        }
        return heart;
    }

    private static Node createStrokedIcon(String pathData, String hexColor, double size) {
        SVGPath path = new SVGPath();
        path.setContent(pathData);
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(hexColor));
        path.setStrokeWidth(1.9);
        double scale = size / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);

        StackPane wrapper = new StackPane(path);
        wrapper.setPrefSize(size, size);
        wrapper.setMinSize(size, size);
        wrapper.setMaxSize(size, size);
        return wrapper;
    }
}
