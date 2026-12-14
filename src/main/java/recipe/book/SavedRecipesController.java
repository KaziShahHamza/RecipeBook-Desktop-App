package recipe.book;

import java.sql.SQLException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * Controller for the inline "Saved Recipes" view inside {@link MainShellController}.
 */
public class SavedRecipesController {

    @FXML private FlowPane cardContainer;

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private MainShellController shell;

    /**
     * Attaches the host shell and loads the signed-in user's saved recipes.
     *
     * @param shell the parent {@link MainShellController}
     */
    public void setShell(MainShellController shell) {
        this.shell = shell;
        loadSavedRecipes();
    }

    private void loadSavedRecipes() {
        cardContainer.getChildren().clear();
        try {
            List<Recipe> savedRecipes = recipeDAO.findSavedByUserId(Session.loggedInUserId);
            if (savedRecipes.isEmpty()) {
                cardContainer.getChildren().add(UIHelper.createEmptyState(
                        "No saved recipes yet",
                        "Open Browse All and click Save on recipes you want to keep."));
                return;
            }
            for (Recipe recipe : savedRecipes) {
                cardContainer.getChildren().add(buildSavedCard(recipe));
            }
            RecipeCardFactory.animateCardsEntrance(cardContainer.getChildren());
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Failed to load saved recipes.", true);
        }
    }

    private VBox buildSavedCard(Recipe recipe) {
        VBox card = RecipeCardFactory.createCard(recipe, r -> {
            if (shell != null) {
                shell.showRecipeDetails(r, shell::showSaved);
            }
        });

        Button unsaveBtn = new Button("Remove");
        unsaveBtn.getStyleClass().add("danger-button");
        UIHelper.applyButtonFeedback(unsaveBtn);
        unsaveBtn.setOnAction(e -> unsaveRecipe(recipe));

        card.getChildren().add(unsaveBtn);
        return card;
    }

    private void unsaveRecipe(Recipe recipe) {
        try {
            recipeDAO.unsaveRecipe(Session.loggedInUserId, recipe.getId());
            UIHelper.showToast(cardContainer, "Removed from saved recipes.");
            loadSavedRecipes();
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Failed to remove saved recipe.", true);
        }
    }
}
