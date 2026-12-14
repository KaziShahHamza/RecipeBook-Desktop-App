package recipe.book;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import recipe.book.util.RecipeCardFactory;

/**
 * Controller for the inline Recipe Details view inside {@link MainShellController}.
 */
public class RecipeDetailsViewController {

    @FXML private Label nameLabel;
    @FXML private FlowPane badgesPane;
    @FXML private Label ingredientsLabel;
    @FXML private Label descriptionLabel;
    @FXML private ImageView recipeImageView;
    @FXML private Label photoPlaceholderLabel;

    private Runnable onBackAction;

    /**
     * Populates the details view for the given recipe and wires the back action.
     *
     * @param recipe the recipe to display
     * @param onBack callback invoked when the user clicks Back
     */
    public void setRecipe(Recipe recipe, Runnable onBack) {
        this.onBackAction = onBack;

        nameLabel.setText(recipe.getName());
        ingredientsLabel.setText(recipe.getIngredients());
        descriptionLabel.setText(recipe.getDescription());

        badgesPane.getChildren().clear();
        addPill(recipe.getCategory(), "pill-badge");
        addPill(recipe.getCookingTime() + " min", "pill-badge-time");
        addPill(recipe.getDifficulty(), "pill-badge");
        addPill("Budget: " + recipe.getBudget(), "pill-badge");

        Image image = RecipeCardFactory.loadRecipeImage(recipe.getImageFile());
        if (image != null && !image.isError()) {
            recipeImageView.setImage(image);
            RecipeCardFactory.applyCenterCrop(recipeImageView, image, 300.0, 240.0, 12.0);
            recipeImageView.setVisible(true);
            photoPlaceholderLabel.setVisible(false);
        } else {
            recipeImageView.setImage(null);
            recipeImageView.setVisible(false);
            photoPlaceholderLabel.setVisible(true);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        if (onBackAction != null) {
            onBackAction.run();
        }
    }

    private void addPill(String text, String styleClass) {
        if (text != null && !text.isBlank()) {
            Label pill = new Label(text.trim());
            pill.getStyleClass().add(styleClass);
            badgesPane.getChildren().add(pill);
        }
    }
}
