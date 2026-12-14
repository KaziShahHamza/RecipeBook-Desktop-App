package recipe.book;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * Controller for the user's Saved Recipes view.
 */
public class SavedRecipes2Controller {

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private FlowPane cardContainer;
    @FXML
    private Label statusLabel;

    private final RecipeDAO recipeDAO = new RecipeDAO();

    public void initialize() {
        loadSavedRecipeCards();
    }

    private void loadSavedRecipeCards() {
        List<Recipe> savedRecipes = new ArrayList<>();

        try {
            savedRecipes = recipeDAO.findSavedByUserId(Session.loggedInUserId);
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Failed to load saved recipes.");
        }

        cardContainer.getChildren().clear();

        if (savedRecipes.isEmpty()) {
            cardContainer.getChildren().add(UIHelper.createEmptyState(
                    "No saved recipes yet",
                    "Browse recipes and click Save to build your collection."));
            return;
        }

        for (Recipe recipe : savedRecipes) {
            cardContainer.getChildren().add(createRecipeCard(recipe));
        }
    }

    private VBox createRecipeCard(Recipe recipe) {
        VBox card = RecipeCardFactory.createBaseCard(recipe, "saved", 10, 200);

        Button unsaveBtn = new Button("Unsave");
        unsaveBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold;");
        UIHelper.applyButtonFeedback(unsaveBtn);
        unsaveBtn.setOnAction(e -> {
            unsaveRecipe(recipe.getId());
            loadSavedRecipeCards();
        });

        VBox.setMargin(unsaveBtn, new Insets(5, 0, 0, 0));
        card.getChildren().add(unsaveBtn);
        return card;
    }

    private void unsaveRecipe(int recipeId) {
        try {
            recipeDAO.unsaveRecipe(Session.loggedInUserId, recipeId);
            statusLabel.setText("Recipe unsaved.");
            UIHelper.showToast(cardContainer, "Recipe removed from saved.");
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Failed to unsave recipe.");
            UIHelper.showToast(cardContainer, "Failed to unsave recipe.", true);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Dashboard2Controller controller = UIHelper.switchScene(
                    event, "/recipe/book/dashboard2.fxml", "Dashboard");
            controller.setUser(Session.loggedInUserId, Session.loggedInUsername);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
