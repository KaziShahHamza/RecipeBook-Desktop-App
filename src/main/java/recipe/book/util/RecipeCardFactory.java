package recipe.book.util;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.function.Consumer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import recipe.book.Recipe;
import recipe.book.RecipeDetailsController;

/**
 * Builds visual photo recipe cards with pill badges shared across Dashboard,
 * Browse, and Saved views.
 */
public final class RecipeCardFactory {

    private static final double CARD_WIDTH = 250.0;
    private static final double PHOTO_WIDTH = 226.0;
    private static final double PHOTO_HEIGHT = 135.0;

    private RecipeCardFactory() {
        // Utility class; prevent instantiation.
    }

    /**
     * Creates a visual photo recipe card wired to open {@code RecipeDetails.fxml}
     * via scene switching when clicked.
     *
     * @param recipe     the recipe to render
     * @param originView identifier passed to {@link RecipeDetailsController} for back navigation
     * @param padding    card inner padding in pixels (minimum 12px enforced)
     * @param prefHeight minimum card height in pixels
     * @return a styled {@link VBox} ready for optional action buttons
     */
    public static VBox createBaseCard(Recipe recipe, String originView, double padding, double prefHeight) {
        return createCard(recipe, padding, prefHeight, sourceNode ->
                openRecipeDetails(sourceNode, recipe, originView));
    }

    /**
     * Creates a visual photo recipe card wired to a custom click handler,
     * allowing host views (such as the sidebar shell) to open details inline.
     *
     * @param recipe the recipe to render
     * @param onOpen callback invoked when the card is clicked
     * @return a styled {@link VBox} ready for optional action buttons
     */
    public static VBox createCard(Recipe recipe, Consumer<Recipe> onOpen) {
        return createCard(recipe, 12, 325, sourceNode -> {
            if (onOpen != null) {
                onOpen.accept(recipe);
            }
        });
    }

    private static VBox createCard(
            Recipe recipe,
            double padding,
            double prefHeight,
            Consumer<Node> clickHandler) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(Math.max(padding, 12)));
        card.setPrefWidth(CARD_WIDTH);
        card.setMinWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        card.setMinHeight(prefHeight);
        card.getStyleClass().add("recipe-card");
        card.setCursor(Cursor.HAND);

        StackPane photoBanner = buildPhotoBanner(recipe);
        attachHoverAnimation(card, photoBanner);

        Label nameLabel = new Label(recipe.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxHeight(44);
        nameLabel.getStyleClass().add("recipe-card-title");

        FlowPane badges = buildPillBadges(recipe);

        Label descLabel = new Label(UIHelper.shorten(recipe.getDescription(), 78));
        descLabel.setWrapText(true);
        descLabel.getStyleClass().add("recipe-card-meta");

        // Push any caller-added footer actions to a consistent bottom baseline across cards.
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(photoBanner, nameLabel, badges, descLabel, spacer);

        // Ignore clicks on embedded action buttons so Edit/Delete/Save/Love do not trigger navigation.
        card.setOnMouseClicked(event -> {
            if (!isInsideButton(event.getTarget())) {
                clickHandler.accept((Node) event.getSource());
            }
        });

        return card;
    }

    private static StackPane buildPhotoBanner(Recipe recipe) {
        StackPane banner = new StackPane();
        banner.setPrefSize(PHOTO_WIDTH, PHOTO_HEIGHT);
        banner.setMinSize(PHOTO_WIDTH, PHOTO_HEIGHT);
        banner.setMaxSize(PHOTO_WIDTH, PHOTO_HEIGHT);
        banner.setStyle("-fx-background-color: #EFECE6; -fx-background-radius: 10;");

        // Clip the banner so inner image hover-zoom stays cleanly inside the rounded frame.
        Rectangle bannerClip = new Rectangle(PHOTO_WIDTH, PHOTO_HEIGHT);
        bannerClip.setArcWidth(20);
        bannerClip.setArcHeight(20);
        banner.setClip(bannerClip);

        Image image = loadRecipeImage(recipe.getImageFile());
        if (image != null && !image.isError()) {
            ImageView imageView = new ImageView(image);
            applyCenterCrop(imageView, image, PHOTO_WIDTH, PHOTO_HEIGHT, 0.0);
            banner.getChildren().add(imageView);
        } else {
            Label placeholder = new Label(valueOrFallback(recipe.getCategory(), "Recipe"));
            placeholder.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8C7362;");
            banner.getChildren().add(placeholder);
        }

        // Overlay cooking-time pill in the top-right corner of the photo.
        Label timePill = new Label(recipe.getCookingTime() + " min");
        timePill.getStyleClass().add("pill-badge-time");
        StackPane.setAlignment(timePill, Pos.TOP_RIGHT);
        StackPane.setMargin(timePill, new Insets(8, 8, 0, 0));
        banner.getChildren().add(timePill);

        return banner;
    }

    private static FlowPane buildPillBadges(Recipe recipe) {
        FlowPane badges = new FlowPane(6, 6);
        addBadge(badges, recipe.getCategory());
        addBadge(badges, recipe.getDifficulty());
        addBadge(badges, recipe.getBudget());
        return badges;
    }

    private static void addBadge(FlowPane container, String text) {
        if (text != null && !text.isBlank()) {
            Label pill = new Label(text.trim());
            pill.getStyleClass().add("pill-badge");
            container.getChildren().add(pill);
        }
    }

    /**
     * Loads a recipe image at its natural aspect ratio from the local resources
     * directory or classpath.
     *
     * @param imageFile filename stored on the recipe record
     * @return loaded {@link Image}, or {@code null} if unavailable
     */
    public static Image loadRecipeImage(String imageFile) {
        if (imageFile == null || imageFile.isBlank()) {
            return null;
        }
        File diskFile = new File("src/main/resources/images/" + imageFile);
        if (diskFile.exists()) {
            return new Image(diskFile.toURI().toString(), 0, 0, true, true);
        }
        URL resource = RecipeCardFactory.class.getResource("/images/" + imageFile);
        if (resource != null) {
            return new Image(resource.toExternalForm(), 0, 0, true, true);
        }
        return null;
    }

    /**
     * Configures an {@link ImageView} to fill {@code targetW x targetH} via
     * center-cropping (no stretching) with rounded corners.
     *
     * @param imageView    the target image view
     * @param image        the loaded image
     * @param targetW      target container width
     * @param targetH      target container height
     * @param cornerRadius corner radius in pixels
     */
    public static void applyCenterCrop(
            ImageView imageView, Image image, double targetW, double targetH, double cornerRadius) {
        imageView.setFitWidth(targetW);
        imageView.setFitHeight(targetH);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        double imgW = image.getWidth();
        double imgH = image.getHeight();
        if (imgW > 0 && imgH > 0) {
            double targetRatio = targetW / targetH;
            double imgRatio = imgW / imgH;

            double cropW = imgW;
            double cropH = imgH;
            if (imgRatio > targetRatio) {
                cropW = imgH * targetRatio;
            } else {
                cropH = imgW / targetRatio;
            }
            double x = (imgW - cropW) / 2.0;
            double y = (imgH - cropH) / 2.0;
            imageView.setViewport(new Rectangle2D(x, y, cropW, cropH));
        }

        if (cornerRadius > 0) {
            Rectangle clip = new Rectangle(targetW, targetH);
            clip.setArcWidth(cornerRadius * 2);
            clip.setArcHeight(cornerRadius * 2);
            imageView.setClip(clip);
        }
    }

    /**
     * Styles a button as a social-media style heart toggle with an SVG heart icon and count.
     *
     * @param button the button to update
     * @param loved  true for active/clicked state, false for unloved clickable state
     * @param count  total love count to display beside the heart
     */
    public static void updateLoveButton(Button button, boolean loved, int count) {
        button.setGraphic(IconFactory.heart(loved));
        button.setGraphicTextGap(6);
        button.setText(String.valueOf(count));
        button.getStyleClass().removeAll("love-btn", "love-btn-active", "pill-badge-love");
        button.getStyleClass().add(loved ? "love-btn-active" : "love-btn");
    }

    /**
     * Plays a snappy pop-bounce animation on the heart button when toggled.
     *
     * @param button the heart button to animate
     */
    public static void animateHeartPop(Button button) {
        ScaleTransition popUp = new ScaleTransition(Duration.millis(110), button);
        popUp.setToX(1.22); popUp.setToY(1.22); popUp.setInterpolator(Interpolator.EASE_OUT);
        ScaleTransition settle = new ScaleTransition(Duration.millis(130), button);
        settle.setToX(1.0); settle.setToY(1.0); settle.setInterpolator(Interpolator.EASE_IN);
        new SequentialTransition(popUp, settle).play();
    }

    /**
     * Animates a list of recipe cards with a staggered fade-in and upward glide.
     *
     * @param cards the card nodes to animate
     */
    public static void animateCardsEntrance(List<Node> cards) {
        for (int i = 0; i < cards.size(); i++) {
            Node card = cards.get(i);
            card.setOpacity(0.0);
            card.setTranslateY(16.0);
            FadeTransition fade = new FadeTransition(Duration.millis(240), card);
            fade.setFromValue(0.0); fade.setToValue(1.0); fade.setInterpolator(Interpolator.EASE_OUT);
            TranslateTransition slide = new TranslateTransition(Duration.millis(260), card);
            slide.setFromY(16.0); slide.setToY(0.0); slide.setInterpolator(Interpolator.EASE_OUT);
            ParallelTransition pt = new ParallelTransition(fade, slide);
            pt.setDelay(Duration.millis(Math.min(i * 45.0, 360.0)));
            pt.play();
        }
    }

    private static boolean isInsideButton(Object target) {
        if (!(target instanceof Node node)) {
            return false;
        }
        Node current = node;
        while (current != null) {
            if (current instanceof Button) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private static void attachHoverAnimation(VBox card, StackPane photoBanner) {
        Node photoNode = photoBanner.getChildren().stream()
                .filter(n -> n instanceof ImageView)
                .findFirst()
                .orElse(null);

        card.setOnMouseEntered(e -> {
            animateCard(card, 1.015, -4.0);
            if (photoNode != null) {
                animatePhotoZoom(photoNode, 1.07);
            }
        });
        card.setOnMouseExited(e -> {
            animateCard(card, 1.0, 0.0);
            if (photoNode != null) {
                animatePhotoZoom(photoNode, 1.0);
            }
        });
    }

    private static void animatePhotoZoom(Node photoNode, double scale) {
        ScaleTransition zoom = new ScaleTransition(Duration.millis(220), photoNode);
        zoom.setToX(scale);
        zoom.setToY(scale);
        zoom.setInterpolator(Interpolator.EASE_OUT);
        zoom.play();
    }

    private static void animateCard(VBox card, double scale, double translateY) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
        st.setToX(scale); st.setToY(scale);
        TranslateTransition tt = new TranslateTransition(Duration.millis(150), card);
        tt.setToY(translateY);
        new ParallelTransition(st, tt).play();
    }

    private static void openRecipeDetails(Node sourceNode, Recipe recipe, String originView) {
        try {
            RecipeDetailsController controller = UIHelper.switchScene(
                    sourceNode, "/recipe/book/RecipeDetails.fxml", "Recipe Details - " + recipe.getName());
            controller.setRecipe(recipe, originView);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String valueOrFallback(String value, String fallback) {
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
