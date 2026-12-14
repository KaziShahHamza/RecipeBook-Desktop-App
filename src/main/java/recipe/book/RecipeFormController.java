package recipe.book;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.UUID;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * Controller for the dedicated Add / Edit Recipe form view inside {@link MainShellController}.
 */
public class RecipeFormController {

    @FXML private Label formTitleLabel;
    @FXML private Label formSubtitleLabel;
    @FXML private TextField recipeNameField;
    @FXML private TextField cookingTimeField;
    @FXML private RadioButton breakfastRadio, lunchRadio, dinnerRadio;
    @FXML private RadioButton budget100, budget250, budget500;
    @FXML private RadioButton easyRadio, mediumRadio, hardRadio;
    @FXML private TextArea ingredientsField;
    @FXML private TextArea descriptionField;
    @FXML private ImageView recipeImageView;
    @FXML private Label imagePathLabel;
    @FXML private Label statusLabel;
    @FXML private Button saveButton;

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private MainShellController shell;
    private Recipe editingRecipe;
    private String savedImageFileName;

    @FXML
    private void initialize() {
        ToggleGroup categoryGroup = new ToggleGroup();
        breakfastRadio.setToggleGroup(categoryGroup);
        lunchRadio.setToggleGroup(categoryGroup);
        dinnerRadio.setToggleGroup(categoryGroup);

        ToggleGroup budgetGroup = new ToggleGroup();
        budget100.setToggleGroup(budgetGroup);
        budget250.setToggleGroup(budgetGroup);
        budget500.setToggleGroup(budgetGroup);

        ToggleGroup difficultyGroup = new ToggleGroup();
        easyRadio.setToggleGroup(difficultyGroup);
        mediumRadio.setToggleGroup(difficultyGroup);
        hardRadio.setToggleGroup(difficultyGroup);
    }

    /**
     * Attaches the host shell for post-save and cancel navigation.
     *
     * @param shell the parent {@link MainShellController}
     */
    public void setShell(MainShellController shell) {
        this.shell = shell;
    }

    /**
     * Switches the form into Edit mode and pre-fills all fields from the given recipe.
     *
     * @param recipe the existing recipe to edit
     */
    public void setRecipeForEdit(Recipe recipe) {
        this.editingRecipe = recipe;
        this.savedImageFileName = recipe.getImageFile();

        formTitleLabel.setText("Edit Recipe");
        formSubtitleLabel.setText("Update the details of \"" + recipe.getName() + "\".");
        saveButton.setText("Update Recipe");

        recipeNameField.setText(recipe.getName());
        cookingTimeField.setText(String.valueOf(recipe.getCookingTime()));
        ingredientsField.setText(recipe.getIngredients());
        descriptionField.setText(recipe.getDescription());

        selectRadio(recipe.getCategory(), breakfastRadio, lunchRadio, dinnerRadio);
        selectRadio(recipe.getBudget(), budget100, budget250, budget500);
        selectRadio(recipe.getDifficulty(), easyRadio, mediumRadio, hardRadio);

        if (savedImageFileName != null && !savedImageFileName.isBlank()) {
            imagePathLabel.setText(savedImageFileName);
            Image image = RecipeCardFactory.loadRecipeImage(savedImageFileName);
            if (image != null) {
                recipeImageView.setImage(image);
                RecipeCardFactory.applyCenterCrop(recipeImageView, image, 226.0, 160.0, 10.0);
            }
        }
    }

    @FXML
    private void handleChooseImage(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Recipe Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        File selected = chooser.showOpenDialog(recipeNameField.getScene().getWindow());
        if (selected == null) {
            return;
        }

        try {
            File targetDir = new File("src/main/resources/images");
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
            String fileName = UUID.randomUUID() + "_" + selected.getName();
            File dest = new File(targetDir, fileName);
            Files.copy(selected.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            savedImageFileName = fileName;
            imagePathLabel.setText(selected.getName());
            Image preview = new Image(dest.toURI().toString(), 0, 0, true, true);
            recipeImageView.setImage(preview);
            RecipeCardFactory.applyCenterCrop(recipeImageView, preview, 226.0, 160.0, 10.0);
        } catch (IOException e) {
            e.printStackTrace();
            setStatus("Failed to load image file.", true);
        }
    }

    @FXML
    private void handleSaveRecipe(ActionEvent event) {
        String name = recipeNameField.getText().trim();
        String ingredients = ingredientsField.getText().trim();
        String description = descriptionField.getText().trim();
        String category = getSelectedText(breakfastRadio, lunchRadio, dinnerRadio);
        String budget = getSelectedText(budget100, budget250, budget500);
        String difficulty = getSelectedText(easyRadio, mediumRadio, hardRadio);

        if (name.isEmpty() || ingredients.isEmpty() || category == null || budget == null || difficulty == null) {
            setStatus("Please fill all required fields.", true);
            return;
        }
        if (!Validator.isRecipeNameValid(name)) {
            setStatus("Recipe name must be at least 6 characters.", true);
            return;
        }
        if (!Validator.isIngredientsValid(ingredients)) {
            setStatus("Ingredients must be at least 8 characters.", true);
            return;
        }
        if (!Validator.isDescriptionValid(description)) {
            setStatus("Description must be at least 20 characters.", true);
            return;
        }

        int cookingTime;
        try {
            cookingTime = Integer.parseInt(cookingTimeField.getText().trim());
        } catch (NumberFormatException e) {
            setStatus("Cooking time must be a valid number.", true);
            return;
        }
        if (!Validator.isCookingTimeValid(cookingTime)) {
            setStatus("Cooking time must be between 5 and 240 minutes.", true);
            return;
        }

        try {
            if (editingRecipe == null) {
                Recipe newRecipe = new Recipe(0, name, ingredients, description, category,
                        budget, cookingTime, difficulty, savedImageFileName);
                recipeDAO.insert(Session.loggedInUserId, newRecipe);
                UIHelper.showToast(saveButton, "Recipe saved successfully!");
            } else {
                Recipe updated = new Recipe(editingRecipe.getId(), name, ingredients, description,
                        category, budget, cookingTime, difficulty, savedImageFileName);
                recipeDAO.update(updated);
                UIHelper.showToast(saveButton, "Recipe updated!");
            }
            if (shell != null) {
                shell.showMyRecipes();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error saving recipe. Please try again.", true);
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (shell != null) {
            shell.showMyRecipes();
        }
    }

    private String getSelectedText(RadioButton... buttons) {
        for (RadioButton b : buttons) {
            if (b.isSelected()) {
                return b.getText();
            }
        }
        return null;
    }

    private void selectRadio(String value, RadioButton... buttons) {
        if (value == null) {
            return;
        }
        for (RadioButton b : buttons) {
            if (b.getText().equalsIgnoreCase(value)) {
                b.setSelected(true);
                return;
            }
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #C0392B; -fx-font-weight: bold;"
                : "-fx-text-fill: #1E8449; -fx-font-weight: bold;");
    }
}
