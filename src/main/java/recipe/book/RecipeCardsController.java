package recipe.book;

import java.io.IOException;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.util.Duration;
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
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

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
    
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(180));

    @FXML private void initialize() {
        usernameLabel.managedProperty().bind(usernameLabel.visibleProperty());
        loginButton.managedProperty().bind(loginButton.visibleProperty());
        logoutButton.managedProperty().bind(logoutButton.visibleProperty());

        if (Session.isLoggedIn()) {
            backButton.setText("Back to Home");
            usernameLabel.setText("User: " + Session.loggedInUsername);
            usernameLabel.setVisible(true);
            loginButton.setVisible(false);
            logoutButton.setVisible(true);
        } else {
            usernameLabel.setVisible(false);
            loginButton.setVisible(true);
            logoutButton.setVisible(false);
            backButton.setText("Back to Login");
        }

        // Trigger live filtering after a short pause while typing in the search field.
        searchDebounce.setOnFinished(e -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchDebounce.playFromStart());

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
        cardContainer.getChildren().clear();
        if (recipes.isEmpty()) {
            cardContainer.getChildren().add(UIHelper.createEmptyState(
                    "No matching recipes found",
                    "Try adjusting your search or filter criteria."));
            return;
        }
        for (Recipe r : recipes) {
            VBox card = createRecipeCard(
                    r.getId(), r.getName(), r.getDescription(), r.getCategory(),
                    r.getBudget(), r.getCookingTime(), r.getDifficulty(),
                    r.getIngredients(), r.getImageFile());
            cardContainer.getChildren().add(card);
        }
    }


    /**
     * Builds a browseable recipe card with Save and Love controls for logged-in users.
     */
    private VBox createRecipeCard(int id, String name, String description, String category,
            String budget, int time, String difficulty, String ingredients, String imageFile) {
        Recipe recipe = new Recipe(id, name, ingredients, description, category, budget, time, difficulty, imageFile);
        VBox card = RecipeCardFactory.createBaseCard(recipe, "recipescards", 10, 200);

        if (Session.loggedInUserId != -1) {
            Button saveBtn = new Button();
            saveBtn.setPrefWidth(100);
            if (isRecipeAlreadySaved(id, Session.loggedInUserId)) {
                markAsSaved(saveBtn);
            } else {
                saveBtn.setText("Save");
                saveBtn.setStyle("-fx-background-color: #28B463; -fx-text-fill: white; -fx-font-weight: bold;");
                UIHelper.applyButtonFeedback(saveBtn);
                saveBtn.setOnAction(e -> {
                    saveRecipeForUser(id, saveBtn);
                    markAsSaved(saveBtn);
                });
            }
            VBox.setMargin(saveBtn, new Insets(5, 0, 0, 0));
            card.getChildren().add(saveBtn);
        }

        int loveCount = getLoveCountForRecipe(id);
        Button loveBtn = new Button();

        if (Session.loggedInUserId != -1) {
            boolean alreadyLoved = isRecipeLovedByUser(id, Session.loggedInUserId);
            RecipeCardFactory.updateLoveButton(loveBtn, alreadyLoved, loveCount);
            UIHelper.applyButtonFeedback(loveBtn);
            loveBtn.setOnAction(e -> {
                try {
                    boolean nowLoved = recipeDAO.toggleLove(Session.loggedInUserId, id);
                    RecipeCardFactory.updateLoveButton(loveBtn, nowLoved, getLoveCountForRecipe(id));
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        } else {
            RecipeCardFactory.updateLoveButton(loveBtn, false, loveCount);
            loveBtn.setDisable(true);
            loveBtn.setTooltip(new Tooltip("Login to love recipes"));
        }

        HBox loveBox = new HBox(loveBtn);
        loveBox.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(loveBox);
        return card;
    }

    private void markAsSaved(Button saveBtn) {
        saveBtn.setText("Saved");
        saveBtn.setDisable(true);
        saveBtn.setStyle("-fx-background-color: #BFC9CA; -fx-text-fill: #2E4053; -fx-font-weight: bold;");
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
            UIHelper.showToast(loveBtn, nowLoved ? "Added to Loved!" : "Removed from Loved.");
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(loveBtn, "Could not update love status.", true);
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

    private void saveRecipeForUser(int recipeId, Button sourceBtn) {
        try {
            boolean saved = recipeDAO.saveRecipe(Session.loggedInUserId, recipeId);
            UIHelper.showToast(sourceBtn, saved ? "Recipe saved!" : "Recipe already saved.");
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(sourceBtn, "Failed to save recipe.", true);
        }
    }


    @FXML
    private void handleLogin(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/login.fxml", "RecipeBook Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        Session.logout();
        try {
            UIHelper.switchScene(event, "/recipe/book/recipescards.fxml", "All Recipes");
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
                Dashboard2Controller controller = UIHelper.switchScene(
                        event, "/recipe/book/dashboard2.fxml", "Dashboard");
                controller.setUser(Session.loggedInUserId, Session.loggedInUsername);
            } else {
                UIHelper.switchScene(event, "/recipe/book/login.fxml", "Login");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    @FXML
    private void handleSearch(ActionEvent event) {
        applyFilters();
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        applyFilters();
    }

    private void applyFilters() {
        String searchTerm = searchField.getText() == null ? "" : searchField.getText().trim();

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

        Integer minTime = parseOptionalInt(minTimeField.getText());
        Integer maxTime = parseOptionalInt(maxTimeField.getText());

        try {
            renderRecipes(recipeDAO.findFiltered(
                    searchTerm, selectedCategories, selectedDifficulties, selectedBudgets, minTime, maxTime));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Integer parseOptionalInt(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            UIHelper.showToast(cardContainer, "Cooking time must be a valid number.", true);
            return null;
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
