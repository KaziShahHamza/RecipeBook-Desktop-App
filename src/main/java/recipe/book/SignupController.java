/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package recipe.book;

/**
 *
 * @author LAPTOPBD
 */

import java.io.IOException;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import recipe.book.dao.UserDAO;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleSignup(ActionEvent event) {
        String username = usernameField.getText();
        String email = emailField.getText();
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

        if (isUsernameOrEmailTaken(username, email)) {
            statusLabel.setText("Username or Email already exists.");
            return;
        }

        String hashedPassword = HashUtil.hashPassword(password);

        try {
            int userId = userDAO.createUser(username, email, hashedPassword);
            Session.loggedInUserId = userId;
            Session.loggedInUsername = username;

            FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard2.fxml"));
            Parent dashboardRoot = loader.load();

            Dashboard2Controller controller = loader.getController();
            controller.setUser(userId, username);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(dashboardRoot));
            stage.setTitle("Dashboard");
            stage.show();
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Signup failed. Username may already exist.");
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Failed to load dashboard.");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isUsernameOrEmailTaken(String username, String email) {
        try {
            return userDAO.existsByUsernameOrEmail(username, email);
        } catch (SQLException e) {
            e.printStackTrace();
            return true; // fail safe: assume taken if error
        }
    }
}