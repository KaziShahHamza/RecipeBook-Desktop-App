/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package recipe.book;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.*;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * FXML Controller class
 *
 * @author LAPTOPBD
 */
public class Dashboard2Controller  {
    @FXML private Label welcomeLabel;
    @FXML private TextField recipeNameField;
    @FXML private TextArea ingredientsField;
    @FXML private Label statusLabel;
    
    @FXML private int userId;
    @FXML private String username;
    
    @FXML private TextArea descriptionField;
    @FXML private RadioButton breakfastRadio, lunchRadio, dinnerRadio;
    @FXML private RadioButton budget100, budget250, budget500;
    @FXML private RadioButton easyRadio, mediumRadio, hardRadio;
    @FXML private TextField cookingTimeField;
    
    @FXML private Label imagePathLabel;
    @FXML private ImageView recipeImageView;

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private String savedImageFileName = null;
    
    @FXML private Recipe selectedRecipe = null;

    @FXML private FlowPane cardContainer;
    
    public void setUser(int id, String name) {
        this.userId = id;
        this.username = name;
        welcomeLabel.setText("Welcome, " + username + "!");
        loadRecipeCards();

    }
    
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
        
        loadRecipeCards();
    }
    
    private String getSelectedRadioText(RadioButton... buttons) {
        for (RadioButton b : buttons) {
            if (b.isSelected()) return b.getText();
        }
        return null;
    }
    
    @FXML
    private void handleSaveRecipe(ActionEvent event) {
        String name = recipeNameField.getText();
        String ingredients = ingredientsField.getText();
        String description = descriptionField.getText();
        String category = getSelectedRadioText(breakfastRadio, lunchRadio, dinnerRadio);
        String budget = getSelectedRadioText(budget100, budget250, budget500);
        String difficulty = getSelectedRadioText(easyRadio, mediumRadio, hardRadio);
        int cookingTime = 0;
        
        if (name.isEmpty() || ingredients.isEmpty() || category == null || budget == null || difficulty == null) {
            statusLabel.setText("Please fill all required fields.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        
        if (!Validator.isRecipeNameValid(name)) {
            statusLabel.setText("Recipe name must be min 6 characters.");
            return;
        }
        
        if (!Validator.isIngredientsValid(ingredients)) {
            statusLabel.setText("Ingredients must be min 8 characters.");
            return;
        }
        
        if (!Validator.isDescriptionValid(description)) {
            statusLabel.setText("Description must be min 20 characters.");
            return;
        }
        
        try {
            cookingTime = Integer.parseInt(cookingTimeField.getText());
        } catch (NumberFormatException e) {
            statusLabel.setText("Cooking time must be a number.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        
        if (!Validator.isCookingTimeValid(cookingTime)) {
            statusLabel.setText("Cooking time must be between 5 to 240 mins.");
            return;
        }
        
        try {
            if (selectedRecipe == null) {
                Recipe newRecipe = new Recipe(0, name, ingredients, description, category,
                        budget, cookingTime, difficulty, savedImageFileName);
                recipeDAO.insert(userId, newRecipe);
                statusLabel.setText("Recipe saved successfully.");
                statusLabel.setStyle("-fx-text-fill: green;");
                UIHelper.showToast(cardContainer, "Recipe saved successfully!");
            } else {
                Recipe updated = new Recipe(selectedRecipe.getId(), name, ingredients, description,
                        category, budget, cookingTime, difficulty, selectedRecipe.getImageFile());
                recipeDAO.update(updated);
                statusLabel.setText("Recipe updated: " + name);
                statusLabel.setStyle("-fx-text-fill: green;");
                UIHelper.showToast(cardContainer, "Recipe updated!");
            }

            clearForm();
            loadRecipeCards();
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Error saving recipe.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void setRadioSelection(String value, RadioButton... buttons) {
        for (RadioButton b : buttons) {
            if (b.getText().equalsIgnoreCase(value)) {
                b.setSelected(true);
                return;
            }
        }
    }
   

    private void clearForm() {
        recipeNameField.clear();
        ingredientsField.clear();
        descriptionField.clear();
        cookingTimeField.clear();

        breakfastRadio.setSelected(false);
        lunchRadio.setSelected(false);
        dinnerRadio.setSelected(false);
        budget100.setSelected(false);
        budget250.setSelected(false);
        budget500.setSelected(false);
        easyRadio.setSelected(false);
        mediumRadio.setSelected(false);
        hardRadio.setSelected(false);
        selectedRecipe = null;
    }

    
    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Session.logout();
            UIHelper.switchScene(event, "/recipe/book/login.fxml", "Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewRecipes(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/recipescards.fxml", "View Recipes");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    @FXML
    private void loadRecipeCards() {
        cardContainer.getChildren().clear();

        try {
            List<Recipe> userRecipes = recipeDAO.findByUserId(userId);
            if (userRecipes.isEmpty()) {
                cardContainer.getChildren().add(UIHelper.createEmptyState(
                        "No recipes yet",
                        "Use the form on the left to add your first recipe."));
                return;
            }
            for (Recipe recipe : userRecipes) {
                VBox card = createRecipeCard(recipe);
                cardContainer.getChildren().add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    
    /**
     * Builds a dashboard recipe card with Edit and Delete actions for the current user's recipe.
     */
    private VBox createRecipeCard(Recipe recipe) {
        VBox card = RecipeCardFactory.createBaseCard(recipe, "dashboard2", 20, 250);

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white; -fx-font-weight: bold;");
        UIHelper.applyButtonFeedback(editBtn);
        editBtn.setOnAction(e -> loadRecipeIntoForm(recipe));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #A04000; -fx-text-fill: white; -fx-font-weight: bold;");
        UIHelper.applyButtonFeedback(deleteBtn);
        deleteBtn.setOnAction(e -> deleteRecipe(recipe));

        HBox buttonBox = new HBox(10, editBtn, deleteBtn);
        card.getChildren().add(buttonBox);
        return card;
    }

    @FXML
    private void handleSavedRecipes2(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/SavedRecipes2.fxml", "Saved Recipes");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void loadRecipeIntoForm(Recipe recipe) {
        selectedRecipe = recipe;

        recipeNameField.setText(recipe.getName());
        ingredientsField.setText(recipe.getIngredients());
        descriptionField.setText(recipe.getDescription());
        cookingTimeField.setText(String.valueOf(recipe.getCookingTime()));

        setRadioSelection(recipe.getCategory(), breakfastRadio, lunchRadio, dinnerRadio);
        setRadioSelection(recipe.getBudget(), budget100, budget250, budget500);
        setRadioSelection(recipe.getDifficulty(), easyRadio, mediumRadio, hardRadio);

        statusLabel.setText("Editing recipe: " + recipe.getName());
        statusLabel.setStyle("-fx-text-fill: orange;");
    }


    private void deleteRecipe(Recipe recipe) {
        try {
            recipeDAO.deleteById(recipe.getId());
            statusLabel.setText("Recipe deleted: " + recipe.getName());
            statusLabel.setStyle("-fx-text-fill: green;");
            UIHelper.showToast(cardContainer, "Recipe deleted: " + recipe.getName());
            loadRecipeCards();
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Error deleting recipe.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    
    
    private String shorten(String text, int maxLength) {
        if (text == null) return "No description.";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    } 
    
    @FXML
    private void handleChooseImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Recipe Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            try {
                // Generate unique filename
                String fileName = UUID.randomUUID().toString() + "_" + selectedFile.getName();
                File destDir = new File("src/main/resources/images");
                if (!destDir.exists()) destDir.mkdirs();

                File destFile = new File(destDir, fileName);
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                imagePathLabel.setText("Selected: " + fileName);
                recipeImageView.setImage(new Image(destFile.toURI().toString()));
                savedImageFileName = fileName; // Save to DB later

            } catch (IOException e) {
                e.printStackTrace();
                imagePathLabel.setText("Image upload failed.");
            }
        }
    }

    
    
}
