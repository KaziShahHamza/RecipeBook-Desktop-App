/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML.java to edit this template
 */
package recipe.book;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import recipe.book.dao.DatabaseSeeder;
import recipe.book.util.UIHelper;

/**
 * Entry point for the RecipeBook JavaFX desktop application.
 */
public class RecipeBook extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Ensure database schema and demo data exist before loading the UI.
        DatabaseSeeder.initialize();

        Parent root = FXMLLoader.load(getClass().getResource("login.fxml"));
        Scene scene = new Scene(root, UIHelper.WINDOW_WIDTH, UIHelper.WINDOW_HEIGHT);
        UIHelper.applyTheme(scene);
        stage.setTitle("RecipeBook Login");
        stage.setScene(scene);
        UIHelper.configureStage(stage);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
    
}
