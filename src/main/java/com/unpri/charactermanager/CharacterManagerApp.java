package com.unpri.charactermanager;

import java.io.IOException;
import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import com.unpri.charactermanager.view.CharacterController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CharacterManagerApp extends Application {

    private static final String APP_TITLE = "Character Manager v0.8 (TP19)";
    private static final String FXML_PATH =
            "/com/unpri/charactermanager/view/CharacterView.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        CharacterManager manager = createInitialManager();

        FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_PATH));
        Parent root = loader.load();

        CharacterController controller = loader.getController();
        controller.setManager(manager);

        Scene scene = new Scene(root);
        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.show();
    }

    private CharacterManager createInitialManager() {
        CharacterManager manager = new CharacterManager();
        manager.addCharacter(new Character("Arjuna", CharacterType.WARRIOR, 5));
        manager.addCharacter(new Character("Merlin", CharacterType.MAGE, 3));
        manager.addCharacter(new Character("Athena", CharacterType.ARCHER, 4));
        return manager;
    }

    public static void main(String[] args) {
        launch(args);
    }
}