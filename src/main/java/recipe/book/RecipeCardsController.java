package recipe.book;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Button;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import recipe.book.dao.RecipeDAO;

public class RecipeCardsController {
    private final RecipeDAO recipeDAO = new RecipeDAO();
    @FXML private FlowPane cardContainer;
    @FXML private TextField searchField;
    @FXML private CheckBox catBreakfast, catLunch, catDinner;
    @FXML private CheckBox diffEasy, diffMedium, diffHard;
    @FXML private CheckBox budget100, budget250, budget500;
    @FXML private TextField minTimeField, maxTimeField;
    @FXML private Button backButton;
    @FXML
    private Label usernameLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button logoutButton;
    
    @FXML private void initialize() {
        if (Session.isLoggedIn()) {
            backButton.setText("Back to Home");
            usernameLabel.setText("👤 " + Session.loggedInUsername);
            usernameLabel.setVisible(true);
            loginButton.setVisible(false);
            logoutButton.setVisible(true);
        } else {
            usernameLabel.setVisible(false);
            loginButton.setVisible(true);
            logoutButton.setVisible(false);
            backButton.setText("Back to Login");
        }
        
        loadRecipeCards();
    }

    @FXML
    private void loadRecipeCards() {
        try {
            renderRecipes(recipeDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void renderRecipes(List<Recipe> recipes) {
        for (Recipe r : recipes) {
            VBox card = createRecipeCard(
                    r.getId(), r.getName(), r.getDescription(), r.getCategory(),
                    r.getBudget(), r.getCookingTime(), r.getDifficulty(),
                    r.getIngredients(), r.getImageFile());
            cardContainer.getChildren().add(card);
        }
    }


private VBox createRecipeCard(int id, String name, String description, String category, String budget, int time, String difficulty, String ingredients, String imageFile) {
    VBox card = new VBox(6);
    card.setPadding(new Insets(10));
    card.setPrefSize(200, 200);
    card.setStyle("""
        -fx-background-color: #ffffff;
        -fx-border-color: #D35400;
        -fx-border-radius: 10;
        -fx-background-radius: 10;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 2, 2);
    """);

    Label nameLabel = new Label(name);
    nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #A04000;");

    Label descLabel = new Label(shorten(description, 80));
    descLabel.setWrapText(true);
    descLabel.setStyle("-fx-text-fill: #4E342E;");

    Label categoryLabel = new Label("Category: " + (category != null ? category : "N/A"));
    Label budgetLabel = new Label("Budget: " + (budget != null ? budget : "N/A"));
    Label timeLabel = new Label("Time: " + time + " min");
    Label difficultyLabel = new Label("Difficulty: " + (difficulty != null ? difficulty : "N/A"));
    Label ingredientsLabel = new Label(ingredients);

    for (Label lbl : List.of(categoryLabel, budgetLabel, timeLabel, difficultyLabel, ingredientsLabel)) {
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4E342E;");
    }



    // Handle card click (not on button) for detail view
    card.setOnMouseClicked(event -> {
        if (!(event.getTarget() instanceof Button)) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("RecipeDetails.fxml"));
                Parent detailRoot = loader.load();

                RecipeDetailsController controller = loader.getController();
                controller.setRecipe(
                    new Recipe(id, name, ingredients, description, category, budget, time, difficulty, imageFile),
                    "recipescards"
                );

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(detailRoot));
                stage.setTitle("Recipe Details - " + name);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    });

    card.getChildren().addAll(nameLabel, descLabel, categoryLabel, budgetLabel, timeLabel, difficultyLabel, ingredientsLabel);

        // Create Save/Saved button only if user is logged in
    if (Session.loggedInUserId != -1) {
        Button saveBtn = new Button();
        saveBtn.setPrefWidth(100);
        
        if (isRecipeAlreadySaved(id, Session.loggedInUserId)) {
            saveBtn.setText("Saved");
            saveBtn.setDisable(true);
            saveBtn.setStyle("-fx-background-color: #BFC9CA; -fx-text-fill: #2E4053; -fx-font-weight: bold;");
        } else {
            saveBtn.setText("Save");
            saveBtn.setStyle("-fx-background-color: #28B463; -fx-text-fill: white; -fx-font-weight: bold;");
            saveBtn.setOnAction(e -> {
                saveRecipeForUser(id);
                saveBtn.setText("Saved");
                saveBtn.setDisable(true);
                saveBtn.setStyle("-fx-background-color: #BFC9CA; -fx-text-fill: #2E4053; -fx-font-weight: bold;");
            });
        }

        VBox.setMargin(saveBtn, new Insets(5, 0, 0, 0));
        card.getChildren().add(saveBtn);
    }
    
int loveCount = getLoveCountForRecipe(id);

// ❤️ Love Button and Count
Button loveBtn = new Button();
loveBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px;");
Label loveCountLabel = new Label(String.valueOf(loveCount));
loveCountLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #A04000; -fx-font-weight: bold;");

// If user logged in, allow interaction
if (Session.loggedInUserId != -1) {
    boolean alreadyLoved = isRecipeLovedByUser(id, Session.loggedInUserId);
    loveBtn.setText(alreadyLoved ? "❤️" : "♡");

    loveBtn.setOnAction(e -> {
        toggleLoveForRecipe(id, Session.loggedInUserId, loveBtn, loveCountLabel);
    });
} else {
    // User not logged in — show static ♡ and disable
    loveBtn.setText("♡");
    loveBtn.setDisable(true);
    loveBtn.setTooltip(new Tooltip("Login to love recipes"));
}

// Combine icon and count in an HBox
HBox loveBox = new HBox(4);
loveBox.getChildren().addAll(loveBtn, loveCountLabel);
loveBox.setAlignment(Pos.CENTER_LEFT);

// Add to card layout
HBox actionRow = new HBox(10);
actionRow.getChildren().addAll( loveBox);
card.getChildren().add(actionRow);


    
    return card;
}

    private int getLoveCountForRecipe(int recipeId) {
        try {
            return recipeDAO.getLoveCount(recipeId);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private boolean isRecipeLovedByUser(int recipeId, int userId) {
        try {
            return recipeDAO.isLoved(userId, recipeId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void toggleLoveForRecipe(int recipeId, int userId, Button loveBtn, Label loveCountLabel) {
        try {
            boolean nowLoved = recipeDAO.toggleLove(userId, recipeId);
            loveBtn.setText(nowLoved ? "Loved" : "Love");
            loveCountLabel.setText(String.valueOf(getLoveCountForRecipe(recipeId)));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isRecipeAlreadySaved(int recipeId, int userId) {
        try {
            return recipeDAO.isSaved(userId, recipeId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void saveRecipeForUser(int recipeId) {
        try {
            boolean saved = recipeDAO.saveRecipe(Session.loggedInUserId, recipeId);
            System.out.println(saved ? "Recipe saved." : "Already saved.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        Session.logout();
        // Refresh the page after logout to update view
        try {
            Parent root = FXMLLoader.load(getClass().getResource("recipescards.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("All Recipes");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String shorten(String text, int maxLength) {
        if (text == null) return "No description.";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            if (Session.isLoggedIn()) {
                // Load dashboard2.fxml and set user
                FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard2.fxml"));
                Parent root = loader.load();

                Dashboard2Controller controller = loader.getController();
                controller.setUser(Session.loggedInUserId, Session.loggedInUsername);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Dashboard");
                stage.show();

            } else {
                // Load login page if not logged in
                Parent root = FXMLLoader.load(getClass().getResource("login.fxml"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    @FXML
    private void handleSearch(ActionEvent event) {
        String searchTerm = searchField.getText().trim();
        cardContainer.getChildren().clear();

        try {
            renderRecipes(recipeDAO.findByNameContaining(searchTerm));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        cardContainer.getChildren().clear();

        String searchTerm = searchField.getText().trim();

        List<String> selectedCategories = new ArrayList<>();
        if (catBreakfast.isSelected()) selectedCategories.add("Breakfast");
        if (catLunch.isSelected()) selectedCategories.add("Lunch");
        if (catDinner.isSelected()) selectedCategories.add("Dinner");

        List<String> selectedDifficulties = new ArrayList<>();
        if (diffEasy.isSelected()) selectedDifficulties.add("Easy");
        if (diffMedium.isSelected()) selectedDifficulties.add("Medium");
        if (diffHard.isSelected()) selectedDifficulties.add("Hard");

        List<String> selectedBudgets = new ArrayList<>();
        if (budget100.isSelected()) selectedBudgets.add("100–250");
        if (budget250.isSelected()) selectedBudgets.add("250–500");
        if (budget500.isSelected()) selectedBudgets.add("500+");

        String minTimeStr = minTimeField.getText().trim();
        String maxTimeStr = maxTimeField.getText().trim();
        Integer minTime = minTimeStr.isEmpty() ? null : Integer.parseInt(minTimeStr);
        Integer maxTime = maxTimeStr.isEmpty() ? null : Integer.parseInt(maxTimeStr);

        try {
            renderRecipes(recipeDAO.findFiltered(
                    searchTerm, selectedCategories, selectedDifficulties, selectedBudgets, minTime, maxTime));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleReset(ActionEvent event) {
        // Clear all checkboxes and inputs
        catBreakfast.setSelected(false);
        catLunch.setSelected(false);
        catDinner.setSelected(false);
        diffEasy.setSelected(false);
        diffMedium.setSelected(false);
        diffHard.setSelected(false);
        budget100.setSelected(false);
        budget250.setSelected(false);
        budget500.setSelected(false);

        searchField.clear();
        minTimeField.clear();
        maxTimeField.clear();

        cardContainer.getChildren().clear();
        loadRecipeCards(); // Reload all recipes
    }


}
