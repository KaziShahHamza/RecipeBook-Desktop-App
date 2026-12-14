package recipe.book;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import recipe.book.util.IconFactory;
import recipe.book.util.UIHelper;

/**
 * Persistent application shell with an espresso navigation sidebar and a
 * central content viewport that hosts workspace views.
 */
public class MainShellController {

    @FXML private Label userLabel;
    @FXML private StackPane contentPane;
    @FXML private Button navMyRecipesBtn;
    @FXML private Button navAddRecipeBtn;
    @FXML private Button navBrowseBtn;
    @FXML private Button navSavedBtn;
    @FXML private Button authActionBtn;

    @FXML
    private void initialize() {
        for (Button btn : List.of(navMyRecipesBtn, navAddRecipeBtn, navSavedBtn)) {
            btn.managedProperty().bind(btn.visibleProperty());
        }
        if (Session.isLoggedIn()) {
            userLabel.setText(Session.loggedInUsername);
            authActionBtn.setText("Sign Out");
            authActionBtn.setGraphic(IconFactory.logOut("#44403C", 15));
            showMyRecipes();
        } else {
            navMyRecipesBtn.setVisible(false);
            navAddRecipeBtn.setVisible(false);
            navSavedBtn.setVisible(false);
            userLabel.setText("Guest Mode");
            authActionBtn.setText("Sign In");
            authActionBtn.setGraphic(IconFactory.logIn("#44403C", 15));
            showBrowse();
        }
    }

    /**
     * Updates the displayed username and refreshes the default workspace view.
     *
     * @param username the signed-in user's display name
     */
    public void initUser(String username) {
        if (username != null && !username.isBlank()) {
            userLabel.setText(username);
        }
        showMyRecipes();
    }

    /**
     * Displays the signed-in user's recipes grid inside the content viewport.
     */
    public void showMyRecipes() {
        setActiveNav(navMyRecipesBtn);
        MyRecipesController controller = loadIntoContent("/recipe/book/MyRecipesView.fxml");
        if (controller != null) {
            controller.setShell(this);
        }
    }

    /**
     * Displays the dedicated Add Recipe form inside the content viewport.
     */
    public void showAddRecipe() {
        setActiveNav(navAddRecipeBtn);
        RecipeFormController controller = loadIntoContent("/recipe/book/RecipeFormView.fxml");
        if (controller != null) {
            controller.setShell(this);
        }
    }

    /**
     * Displays the dedicated Edit Recipe form pre-populated with the given recipe.
     *
     * @param recipe the recipe to edit
     */
    public void showEditRecipe(Recipe recipe) {
        setActiveNav(navAddRecipeBtn);
        RecipeFormController controller = loadIntoContent("/recipe/book/RecipeFormView.fxml");
        if (controller != null) {
            controller.setShell(this);
            controller.setRecipeForEdit(recipe);
        }
    }

    /**
     * Displays the Browse All Recipes view inside the content viewport.
     */
    public void showBrowse() {
        setActiveNav(navBrowseBtn);
        BrowseRecipesController controller = loadIntoContent("/recipe/book/BrowseRecipesView.fxml");
        if (controller != null) {
            controller.setShell(this);
        }
    }

    /**
     * Displays the Saved Recipes view inside the content viewport.
     */
    public void showSaved() {
        setActiveNav(navSavedBtn);
        SavedRecipesController controller = loadIntoContent("/recipe/book/SavedRecipesView.fxml");
        if (controller != null) {
            controller.setShell(this);
        }
    }

    /**
     * Displays Recipe Details inline inside the content viewport with a back callback.
     *
     * @param recipe the recipe to display
     * @param onBack action executed when the user clicks Back
     */
    public void showRecipeDetails(Recipe recipe, Runnable onBack) {
        RecipeDetailsViewController controller = loadIntoContent("/recipe/book/RecipeDetailsView.fxml");
        if (controller != null) {
            controller.setRecipe(recipe, onBack);
        }
    }

    @FXML
    private void handleNavMyRecipes(ActionEvent event) {
        showMyRecipes();
    }

    @FXML
    private void handleNavAddRecipe(ActionEvent event) {
        showAddRecipe();
    }

    @FXML
    private void handleNavBrowse(ActionEvent event) {
        showBrowse();
    }

    @FXML
    private void handleNavSaved(ActionEvent event) {
        showSaved();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Session.logout();
            UIHelper.switchScene(event, "/recipe/book/login.fxml", "RecipeBook Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads an FXML view into the central {@code contentPane} with a subtle fade-in
     * and returns its controller instance.
     *
     * @param fxmlPath classpath path to the FXML file
     * @param <T>      expected controller type
     * @return the loaded controller, or {@code null} if loading fails
     */
    public <T> T loadIntoContent(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("FXML resource not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent view = loader.load();
            setContentNode(view);
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void setContentNode(Node node) {
        UIHelper.boostScrollSpeed(node);
        node.setOpacity(0.0);
        contentPane.getChildren().setAll(node);
        FadeTransition fade = new FadeTransition(Duration.millis(160), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    private void setActiveNav(Button activeButton) {
        for (Button btn : List.of(navMyRecipesBtn, navAddRecipeBtn, navBrowseBtn, navSavedBtn)) {
            boolean isActive = btn == activeButton;
            btn.getStyleClass().removeAll("sidebar-nav-btn", "sidebar-nav-btn-active");
            btn.getStyleClass().add(isActive ? "sidebar-nav-btn-active" : "sidebar-nav-btn");
            String iconColor = isActive ? "#FFFFFF" : "#44403C";
            btn.setGraphic(resolveNavIcon(btn, iconColor));
        }
    }

    private Node resolveNavIcon(Button btn, String color) {
        if (btn == navMyRecipesBtn) {
            return IconFactory.book(color, 16);
        }
        if (btn == navAddRecipeBtn) {
            return IconFactory.plusCircle(color, 16);
        }
        if (btn == navBrowseBtn) {
            return IconFactory.compass(color, 16);
        }
        return IconFactory.bookmark(color, 16);
    }
}
