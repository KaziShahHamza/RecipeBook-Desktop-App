package recipe.book;

import java.util.Optional;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import recipe.book.dao.UserDAO;
import recipe.book.util.UIHelper;

/**
 * Controller for the Login view with asynchronous authentication and loading feedback.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        errorLabel.setText("");
        setLoading(true);

        Task<Optional<Integer>> authTask = new Task<>() {
            @Override
            protected Optional<Integer> call() throws Exception {
                return userDAO.authenticate(username, password);
            }
        };

        authTask.setOnSucceeded(e -> {
            Optional<Integer> userIdOpt = authTask.getValue();
            if (userIdOpt.isEmpty()) {
                setLoading(false);
                errorLabel.setText("Invalid username or password.");
                return;
            }
            try {
                Session.loggedInUserId = userIdOpt.get();
                Session.loggedInUsername = username;
                MainShellController shell = UIHelper.switchScene(
                        loginButton, "/recipe/book/MainShell.fxml", "RecipeBook - " + username);
                shell.initUser(username);
            } catch (Exception ex) {
                setLoading(false);
                errorLabel.setText("Failed to open workspace.");
                ex.printStackTrace();
            }
        });

        authTask.setOnFailed(e -> {
            setLoading(false);
            errorLabel.setText("An error occurred. Please try again.");
            authTask.getException().printStackTrace();
        });

        Thread thread = new Thread(authTask, "auth-login-thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
        if (loading) {
            ProgressIndicator spinner = new ProgressIndicator();
            spinner.setPrefSize(16, 16);
            spinner.setMaxSize(16, 16);
            loginButton.setGraphic(spinner);
            loginButton.setGraphicTextGap(8);
            loginButton.setText("Logging in...");
        } else {
            loginButton.setGraphic(null);
            loginButton.setText("Login");
        }
    }

    @FXML
    private void handleSignupLink(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/signup.fxml", "Sign Up");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewRecipes(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/viewrecipes.fxml", "View Recipes");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewCards(ActionEvent event) {
        try {
            Session.logout();
            UIHelper.switchScene(event, "/recipe/book/MainShell.fxml", "RecipeBook - Browse Recipes");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
