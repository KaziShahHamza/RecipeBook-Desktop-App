package recipe.book;

import java.sql.SQLException;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * Controller for the "My Recipes" workspace view inside {@link MainShellController}.
 */
public class MyRecipesController {

    @FXML private FlowPane cardContainer;

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private MainShellController shell;

    /**
     * Attaches the host shell and loads the signed-in user's recipes.
     *
     * @param shell the parent {@link MainShellController}
     */
    public void setShell(MainShellController shell) {
        this.shell = shell;
        loadUserRecipes();
    }

    @FXML
    private void handleAddRecipe(ActionEvent event) {
        if (shell != null) {
            shell.showAddRecipe();
        }
    }

    private void loadUserRecipes() {
        cardContainer.getChildren().clear();
        try {
            List<Recipe> userRecipes = recipeDAO.findByUserId(Session.loggedInUserId);
            if (userRecipes.isEmpty()) {
                cardContainer.getChildren().add(UIHelper.createEmptyState(
                        "No recipes yet",
                        "Click \"+ Add Recipe\" to create your first dish."));
                return;
            }
            for (Recipe recipe : userRecipes) {
                cardContainer.getChildren().add(buildUserRecipeCard(recipe));
            }
            RecipeCardFactory.animateCardsEntrance(cardContainer.getChildren());
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Failed to load your recipes.", true);
        }
    }

    private VBox buildUserRecipeCard(Recipe recipe) {
        VBox card = RecipeCardFactory.createCard(recipe, r -> {
            if (shell != null) {
                shell.showRecipeDetails(r, shell::showMyRecipes);
            }
        });

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("ghost-button");
        UIHelper.applyButtonFeedback(editBtn);
        editBtn.setOnAction(e -> {
            if (shell != null) {
                shell.showEditRecipe(recipe);
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-button");
        UIHelper.applyButtonFeedback(deleteBtn);
        deleteBtn.setOnAction(e -> deleteRecipe(recipe));

        HBox actions = new HBox(8, editBtn, deleteBtn);
        card.getChildren().add(actions);
        return card;
    }

    private void deleteRecipe(Recipe recipe) {
        try {
            recipeDAO.deleteById(recipe.getId());
            UIHelper.showToast(cardContainer, "Recipe deleted.");
            loadUserRecipes();
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Could not delete recipe.", true);
        }
    }
}
