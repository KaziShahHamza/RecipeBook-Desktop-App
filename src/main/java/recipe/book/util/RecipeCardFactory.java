package recipe.book.util;

import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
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
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 2, 2);
            """;

    private RecipeCardFactory() {
        // Utility class; prevent instantiation.
    }

    /**
     * Creates a base recipe card displaying name, shortened description, metadata,
     * and ingredients, wired to open {@code RecipeDetails.fxml} when clicked.
     *
     * @param recipe     the recipe to render
     * @param originView identifier passed to {@link RecipeDetailsController} for back navigation
     * @param padding    card inner padding in pixels
     * @param prefHeight preferred card height in pixels
     * @return a styled {@link VBox} ready for optional action buttons
     */
    public static VBox createBaseCard(Recipe recipe, String originView, double padding, double prefHeight) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(padding));
        card.setPrefSize(200, prefHeight);
        card.setStyle(CARD_STYLE);

        Label nameLabel = new Label(recipe.getName());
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
