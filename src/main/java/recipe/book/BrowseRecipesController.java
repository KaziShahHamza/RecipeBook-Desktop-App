package recipe.book;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import recipe.book.dao.RecipeDAO;
import recipe.book.util.RecipeCardFactory;
import recipe.book.util.UIHelper;

/**
 * Controller for the inline "Browse All Recipes" view inside {@link MainShellController}.
 */
public class BrowseRecipesController {

    @FXML private FlowPane cardContainer;
    @FXML private TextField searchField;
    @FXML private TextField minTimeField;
    @FXML private TextField maxTimeField;
    @FXML private CheckBox catBreakfast, catLunch, catDinner;
    @FXML private CheckBox diffEasy, diffMedium, diffHard;
    @FXML private CheckBox budget100, budget250, budget500;

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(180));
    private MainShellController shell;

    @FXML
    private void initialize() {
        searchDebounce.setOnFinished(e -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchDebounce.playFromStart());
    }

    /**
     * Attaches the host shell and loads all recipes.
     *
     * @param shell the parent {@link MainShellController}
     */
    public void setShell(MainShellController shell) {
        this.shell = shell;
        loadAllRecipes();
    }

    @FXML
    private void handleApplyFilters(ActionEvent event) {
        applyFilters();
    }

    @FXML
    private void handleResetFilters(ActionEvent event) {
        searchField.clear();
        minTimeField.clear();
        maxTimeField.clear();
        for (CheckBox cb : List.of(
                catBreakfast, catLunch, catDinner,
                diffEasy, diffMedium, diffHard,
                budget100, budget250, budget500)) {
            cb.setSelected(false);
        }
        loadAllRecipes();
    }

    private void loadAllRecipes() {
        try {
            renderRecipes(recipeDAO.findAll());
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Failed to load recipes.", true);
        }
    }

    private void applyFilters() {
        String searchTerm = searchField.getText() != null ? searchField.getText().trim() : "";
        List<String> categories = collectChecked(catBreakfast, catLunch, catDinner);
        List<String> difficulties = collectChecked(diffEasy, diffMedium, diffHard);
        List<String> budgets = collectChecked(budget100, budget250, budget500);
        Integer minTime = parseOptionalInt(minTimeField.getText());
        Integer maxTime = parseOptionalInt(maxTimeField.getText());

        try {
            renderRecipes(recipeDAO.findFiltered(searchTerm, categories, difficulties, budgets, minTime, maxTime));
        } catch (SQLException e) {
            e.printStackTrace();
            UIHelper.showToast(cardContainer, "Failed to filter recipes.", true);
        }
    }

    private void renderRecipes(List<Recipe> recipes) {
        cardContainer.getChildren().clear();
        if (recipes.isEmpty()) {
            cardContainer.getChildren().add(UIHelper.createEmptyState(
                    "No matching recipes found",
                    "Try adjusting your search term or filter criteria."));
            return;
        }
        for (Recipe recipe : recipes) {
            cardContainer.getChildren().add(buildBrowseCard(recipe));
        }
        RecipeCardFactory.animateCardsEntrance(cardContainer.getChildren());
    }

    private VBox buildBrowseCard(Recipe recipe) {
        VBox card = RecipeCardFactory.createCard(recipe, r -> {
            if (shell != null) {
                shell.showRecipeDetails(r, shell::showBrowse);
            }
        });

        HBox loveBox = createLoveBox(recipe);
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);
        if (Session.isLoggedIn()) {
            Button saveBtn = createSaveButton(recipe);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            footer.getChildren().addAll(saveBtn, spacer, loveBox);
        } else {
            footer.getChildren().add(loveBox);
        }
        card.getChildren().add(footer);
        return card;
    }

    private Button createSaveButton(Recipe recipe) {
        Button saveBtn = new Button();
        boolean saved = isSaved(recipe.getId());
        if (saved) {
            markSaved(saveBtn);
        } else {
            saveBtn.setText("Save");
            saveBtn.getStyleClass().add("ghost-button");
            UIHelper.applyButtonFeedback(saveBtn);
            saveBtn.setOnAction(e -> {
                try {
                    if (recipeDAO.saveRecipe(Session.loggedInUserId, recipe.getId())) {
                        UIHelper.showToast(cardContainer, "Recipe saved!");
                    }
                    markSaved(saveBtn);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    UIHelper.showToast(cardContainer, "Could not save recipe.", true);
                }
            });
        }
        return saveBtn;
    }

    private void markSaved(Button btn) {
        btn.setText("Saved");
        btn.setDisable(true);
        btn.getStyleClass().removeAll("ghost-button");
        btn.getStyleClass().add("pill-badge");
    }

    private HBox createLoveBox(Recipe recipe) {
        int count = getLoveCount(recipe.getId());
        boolean loved = Session.isLoggedIn() && isLoved(recipe.getId());

        Button loveBtn = new Button();
        RecipeCardFactory.updateLoveButton(loveBtn, loved, count);
        UIHelper.applyButtonFeedback(loveBtn);
        if (Session.isLoggedIn()) {
            loveBtn.setOnAction(e -> {
                try {
                    boolean nowLoved = recipeDAO.toggleLove(Session.loggedInUserId, recipe.getId());
                    RecipeCardFactory.updateLoveButton(loveBtn, nowLoved, getLoveCount(recipe.getId()));
                    RecipeCardFactory.animateHeartPop(loveBtn);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            });
        } else {
            loveBtn.setTooltip(new Tooltip("Sign in to love recipes"));
            loveBtn.setOnAction(e -> UIHelper.showToast(cardContainer, "Sign in to love recipes."));
        }

        HBox box = new HBox(loveBtn);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private boolean isSaved(int recipeId) {
        try {
            return recipeDAO.isSaved(Session.loggedInUserId, recipeId);
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isLoved(int recipeId) {
        try {
            return recipeDAO.isLoved(Session.loggedInUserId, recipeId);
        } catch (SQLException e) {
            return false;
        }
    }

    private int getLoveCount(int recipeId) {
        try {
            return recipeDAO.getLoveCount(recipeId);
        } catch (SQLException e) {
            return 0;
        }
    }

    private List<String> collectChecked(CheckBox... boxes) {
        List<String> selected = new ArrayList<>();
        for (CheckBox box : boxes) {
            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }
        return selected;
    }

    private Integer parseOptionalInt(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
