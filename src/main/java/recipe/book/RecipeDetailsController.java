package recipe.book;

import java.io.File;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import recipe.book.util.UIHelper;

public class RecipeDetailsController {

    @FXML private Label nameLabel, categoryLabel, budgetLabel, timeLabel, difficultyLabel;
    @FXML private Label ingredientsLabel, descriptionLabel;

    private Recipe recipe;
    private String previousPage;
    
    @FXML private ImageView recipeImageView;

    public void setRecipe(Recipe recipe, String previousPage) {
        this.recipe = recipe;
        this.previousPage = previousPage;
        
        nameLabel.setText(recipe.getName());
        categoryLabel.setText("Category: " + recipe.getCategory());
        budgetLabel.setText("Budget: " + recipe.getBudget());
        timeLabel.setText("Cooking Time: " + recipe.getCookingTime() + " min");
        difficultyLabel.setText("Difficulty: " + recipe.getDifficulty());
        ingredientsLabel.setText(recipe.getIngredients());
        descriptionLabel.setText(recipe.getDescription());
        
        if (recipe.getImageFile() != null) {
            File imageFile = new File("src/main/resources/images/" + recipe.getImageFile());
            if (imageFile.exists()) {
                recipeImageView.setImage(new Image(imageFile.toURI().toString()));
            }
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            if ("dashboard2".equals(previousPage)) {
                Dashboard2Controller controller = UIHelper.switchScene(
                        event, "/recipe/book/dashboard2.fxml", "Dashboard");
                controller.setUser(Session.loggedInUserId, Session.loggedInUsername);
            } else if ("recipescards".equals(previousPage)) {
                UIHelper.switchScene(event, "/recipe/book/recipescards.fxml", "All Recipes");
            } else {
                UIHelper.switchScene(event, "/recipe/book/SavedRecipes2.fxml", "Saved Recipes");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
