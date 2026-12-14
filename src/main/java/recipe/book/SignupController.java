package recipe.book;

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
 * Controller for the Sign Up view with asynchronous registration and loading feedback.
 */
public class SignupController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;
    @FXML private Button signupButton;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleSignup(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }
        if (!Validator.isEmailValid(email)) {
            statusLabel.setText("Invalid email format.");
            return;
        }
        if (!Validator.isUsernameValid(username)) {
            statusLabel.setText("Username must be lowercase letters or numbers only.");
            return;
        }
        if (!Validator.isPasswordValid(password)) {
            statusLabel.setText("Password must be min 8 characters, contain uppercase, lowercase, number, and symbol.");
            return;
        }

        statusLabel.setText("");
        setLoading(true);

        Task<Integer> signupTask = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                if (userDAO.existsByUsernameOrEmail(username, email)) {
                    return -1;
                }
                String hashedPassword = HashUtil.hashPassword(password);
                return userDAO.createUser(username, email, hashedPassword);
            }
        };

        signupTask.setOnSucceeded(e -> {
            int userId = signupTask.getValue();
            if (userId < 0) {
                setLoading(false);
                statusLabel.setText("Username or Email already exists.");
                return;
            }
            try {
                Session.loggedInUserId = userId;
                Session.loggedInUsername = username;
                MainShellController shell = UIHelper.switchScene(
                        signupButton, "/recipe/book/MainShell.fxml", "RecipeBook - " + username);
                shell.initUser(username);
            } catch (Exception ex) {
                setLoading(false);
                statusLabel.setText("Failed to open workspace.");
                ex.printStackTrace();
            }
        });

        signupTask.setOnFailed(e -> {
            setLoading(false);
            statusLabel.setText("Signup failed. Please try again.");
            signupTask.getException().printStackTrace();
        });

        Thread thread = new Thread(signupTask, "auth-signup-thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void setLoading(boolean loading) {
        signupButton.setDisable(loading);
        usernameField.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        if (loading) {
            ProgressIndicator spinner = new ProgressIndicator();
            spinner.setPrefSize(16, 16);
            spinner.setMaxSize(16, 16);
            signupButton.setGraphic(spinner);
            signupButton.setGraphicTextGap(8);
            signupButton.setText("Creating account...");
        } else {
            signupButton.setGraphic(null);
            signupButton.setText("Sign Up");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            UIHelper.switchScene(event, "/recipe/book/login.fxml", "RecipeBook Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
