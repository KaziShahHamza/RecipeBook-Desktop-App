package recipe.book.util;

import java.util.List;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import recipe.book.Recipe;
import recipe.book.RecipeDetailsController;

/**
 * Builds consistent recipe card components shared across Dashboard, Browse, and Saved views.
 */
public final class RecipeCardFactory {

    private static final String CARD_STYLE = """
            -fx-background-color: #ffffff;
            -fx-border-color: #D35400;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 6, 0, 0, 2);
            """;

    private static final String CARD_HOVER_STYLE = """
            -fx-background-color: #FFFDF9;
            -fx-border-color: #E67E22;
            -fx-border-width: 1.5;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
            -fx-effect: dropshadow(gaussian, rgba(211,84,0,0.28), 16, 0.1, 0, 6);
            """;

    private RecipeCardFactory() {
        // Utility class; prevent instantiation.
    }

    /**
     * Creates a base recipe card displaying name, shortened description, metadata,
     * and ingredients, wired to open {@code RecipeDetails.fxml} when clicked.
     * Includes hover lift, scale, and shadow elevation animations.
     *
     * @param recipe     the recipe to render
     * @param originView identifier passed to {@link RecipeDetailsController} for back navigation
     * @param padding    card inner padding in pixels
     * @param prefHeight preferred card height in pixels
     * @return a styled {@link VBox} ready for optional action buttons
     */
    public static VBox createBaseCard(Recipe recipe, String originView, double padding, double prefHeight) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(Math.max(padding, 14)));
        card.setPrefWidth(230);
        card.setMinHeight(prefHeight);
        card.setStyle(CARD_STYLE);
        card.setCursor(Cursor.HAND);
        attachHoverAnimation(card);

        Label nameLabel = new Label(recipe.getName());
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #A04000;");

        Label descLabel = new Label(UIHelper.shorten(recipe.getDescription(), 80));
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #4E342E;");

        Label categoryLabel = new Label("Category: " + valueOrNA(recipe.getCategory()));
        Label budgetLabel = new Label("Budget: " + valueOrNA(recipe.getBudget()));
        Label timeLabel = new Label("Time: " + recipe.getCookingTime() + " min");
        Label difficultyLabel = new Label("Difficulty: " + valueOrNA(recipe.getDifficulty()));
        Label ingredientsLabel = new Label("Ingredients: " + valueOrNA(recipe.getIngredients()));

        for (Label lbl : List.of(categoryLabel, budgetLabel, timeLabel, difficultyLabel, ingredientsLabel)) {
            lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4E342E;");
        }

        card.getChildren().addAll(
                nameLabel, descLabel, categoryLabel, budgetLabel, timeLabel, difficultyLabel, ingredientsLabel);

        // Ignore clicks on embedded action buttons so Edit/Delete/Save/Love do not trigger navigation.
        card.setOnMouseClicked(event -> {
            if (!(event.getTarget() instanceof Button)) {
                openRecipeDetails((Node) event.getSource(), recipe, originView);
            }
        });

        return card;
    }

    private static void attachHoverAnimation(VBox card) {
        card.setOnMouseEntered(e -> {
            card.setStyle(CARD_HOVER_STYLE);
            animateCard(card, 1.03, -4.0);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(CARD_STYLE);
            animateCard(card, 1.0, 0.0);
        });
    }

    private static void animateCard(VBox card, double scale, double translateY) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
        st.setToX(scale);
        st.setToY(scale);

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

    private static String valueOrNA(String value) {
        return (value != null && !value.isEmpty()) ? value : "N/A";
    }
}
