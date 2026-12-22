package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

public class CharacterController {

    private static final int MAX_NAME_LENGTH = 20;

    private static final String NORMAL_STYLE =
            "-fx-background-color: #dfe6e9;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;"
            + "-fx-border-color: transparent;"
            + "-fx-border-radius: 6;";

    private static final String HOVER_STYLE =
            "-fx-background-color: #cfd8dc;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;"
            + "-fx-border-color: #607d8b;"
            + "-fx-border-width: 1;"
            + "-fx-border-radius: 6;";

    private static final String SELECTED_STYLE =
            "-fx-background-color: #b2ebf2;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;"
            + "-fx-border-color: #00838f;"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 6;";

    @FXML private Label countLabel;
    @FXML private Label nameCounter;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private Button saveButton;
    @FXML private Button resetButton;
    @FXML private Button deleteButton;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;
    @FXML private Label detailLabel;

    private CharacterManager manager;
    private Character selectedCharacter;
    private Label selectedCard;

    @FXML
    private void initialize() {
        if (typeCombo != null) {
            typeCombo.getItems().setAll(CharacterType.values());
            typeCombo.getSelectionModel().selectFirst();
        }

        if (filterCombo != null) {
            List<String> options = new ArrayList<>();
            options.add("Semua");
            for (CharacterType type : CharacterType.values()) {
                options.add(type.name());
            }
            filterCombo.getItems().setAll(options);
            filterCombo.getSelectionModel().selectFirst();
        }

        if (levelSpinner != null) {
            levelSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, 1));
            levelSpinner.setEditable(true);
        }

        setupNameListener();
        updateDeleteButtonState();
        updateDetailLabel();
        clearMessage();
        refreshList();
    }

    private void setupNameListener() {
        if (nameField == null) {
            return;
        }
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            String current = newVal == null ? "" : newVal;
            updateNameCounter(current);
            updateSaveButtonState(current);
            clearMessage();
        });
        String initial = nameField.getText() == null ? "" : nameField.getText();
        updateNameCounter(initial);
        updateSaveButtonState(initial);
    }

    private void updateNameCounter(String text) {
        if (nameCounter != null) {
            nameCounter.setText(text.length() + "/" + MAX_NAME_LENGTH);
        }
    }

    private void updateSaveButtonState(String text) {
        if (saveButton != null) {
            saveButton.setDisable(text.trim().isEmpty());
        }
    }

    private void updateDeleteButtonState() {
        if (deleteButton != null) {
            deleteButton.setDisable(selectedCharacter == null || manager == null);
        }
    }

    private void updateDetailLabel() {
        if (detailLabel == null) {
            return;
        }
        if (selectedCharacter == null) {
            detailLabel.setText("Belum ada kartu terpilih.");
        } else {
            detailLabel.setText(
                    "Terpilih: " + selectedCharacter.getName()
                    + " | Role: " + selectedCharacter.getType()
                    + " | Lv." + selectedCharacter.getLevel()
                    + " | HP: " + selectedCharacter.getHitPoints()
                    + " | ATK: " + selectedCharacter.getAttackPower());
        }
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        clearSelection();
        refreshList();
    }

    @FXML
    private void handleSave() {
        clearMessage();

        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String nameProblem = validateName(name);
        if (nameProblem != null) {
            showError(nameProblem, nameField);
            nameField.requestFocus();
            return;
        }

        if (manager == null) {
            showError("Model belum terhubung", nameField);
            return;
        }

        int level;
        try {
            levelSpinner.commitValue();
            String rawLevel = (levelSpinner.isEditable() && levelSpinner.getEditor() != null)
                    ? levelSpinner.getEditor().getText().trim()
                    : String.valueOf(levelSpinner.getValue());
            level = Integer.parseInt(rawLevel);
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka", levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        CharacterType role = typeCombo.getValue();
        if (role == null) {
            showError("Role wajib dipilih", typeCombo);
            typeCombo.requestFocus();
            return;
        }

        try {
            Character created = new Character(name, role, level);
            manager.addCharacter(created);
        } catch (IllegalArgumentException ex) {
            String msg = (ex.getMessage() == null || ex.getMessage().isBlank())
                    ? "Data karakter tidak valid"
                    : ex.getMessage();
            showError(msg, levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        resetForm();
        showSuccess("Tersimpan: " + name);
        nameField.requestFocus();
        refreshList();
    }

    @FXML
    private void handleReset() {
        resetForm();
        clearMessage();
        if (nameField != null) {
            nameField.requestFocus();
        }
    }

    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event == null) {
            return;
        }
        if (event.getCode() == KeyCode.ESCAPE) {
            resetForm();
            clearMessage();
            if (nameField != null) {
                nameField.requestFocus();
            }
            event.consume();
            return;
        }
        if (event.isControlDown() && event.getCode() == KeyCode.F) {
            if (filterCombo != null) {
                filterCombo.requestFocus();
                filterCombo.show();
            }
            event.consume();
        }
    }

    @FXML
    private void handleFilter() {
        if (manager == null) {
            return;
        }
        clearSelection();
        refreshList();
    }

    @FXML
    private void handleDelete() {
        if (manager == null || selectedCharacter == null) {
            return;
        }
        String targetName = selectedCharacter.getName();
        boolean removed = manager.removeCharacter(targetName);
        if (removed) {
            clearSelection();
            refreshList();
            showSuccess("Dihapus: " + targetName);
        } else {
            showError("Karakter gagal dihapus", deleteButton);
        }
    }

    private String validateName(String name) {
        if (name.isEmpty()) {
            return "Nama wajib diisi";
        }
        if (name.length() < 3 || name.length() > MAX_NAME_LENGTH) {
            return "Nama harus 3-20 karakter";
        }
        if (!name.matches("[A-Za-z ]+")) {
            return "Nama hanya huruf dan spasi";
        }
        if (manager != null && manager.isNameTaken(name)) {
            return "Nama sudah dipakai";
        }
        return null;
    }

    private void refreshList() {
        if (cardsBox == null) {
            return;
        }
        cardsBox.getChildren().clear();

        if (manager == null) {
            cardsBox.getChildren().add(createEmptyLabel("Belum ada karakter tersimpan"));
            setSummaryText(0, 0, "Menunggu Model");
            updateDeleteButtonState();
            return;
        }

        List<Character> allCharacters = manager.getAllCharacters();
        int total = allCharacters == null ? 0 : allCharacters.size();

        String selectedFilter = (filterCombo == null || filterCombo.getValue() == null)
                ? "Semua"
                : filterCombo.getValue();

        List<Character> displayed;
        if ("Semua".equalsIgnoreCase(selectedFilter)) {
            displayed = allCharacters == null ? List.of() : allCharacters;
        } else {
            try {
                CharacterType targetType = CharacterType.valueOf(selectedFilter);
                displayed = manager.findByType(targetType);
            } catch (IllegalArgumentException ex) {
                displayed = allCharacters == null ? List.of() : allCharacters;
            }
        }

        if (displayed == null || displayed.isEmpty()) {
            cardsBox.getChildren().add(createEmptyLabel("Belum ada karakter tersimpan"));
        } else {
            for (Character c : displayed) {
                if (c != null) {
                    cardsBox.getChildren().add(createCard(c));
                }
            }
        }

        setSummaryText(displayed == null ? 0 : displayed.size(), total, "Siap");
        updateDeleteButtonState();
    }

    private Label createEmptyLabel(String text) {
        Label empty = new Label(text);
        empty.setStyle("-fx-text-fill: #636e72; -fx-font-style: italic; -fx-padding: 12 4;");
        return empty;
    }

    private void setSummaryText(int shown, int total, String stateText) {
        double avgLevel = (manager != null) ? manager.getAverageLevel() : 0.0;
        String avgFormatted = String.format(Locale.US, "%.1f", avgLevel);

        if (countLabel != null) {
            countLabel.setText(shown + " dari " + total);
        }
        if (statusLabel != null) {
            statusLabel.setText(
                    "Tampil: " + shown + " dari " + total
                    + " karakter  |  Rata-rata Lv: " + avgFormatted
                    + "  |  " + stateText);
        }
    }

    private Label createCard(Character c) {
        String info = c.getName()
                + " | " + c.getType()
                + " | Lv." + c.getLevel()
                + " | HP:" + c.getHitPoints()
                + " | ATK:" + c.getAttackPower();

        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(NORMAL_STYLE);

        card.setOnMouseEntered((MouseEvent e) -> {
            if (card != selectedCard) {
                card.setStyle(HOVER_STYLE);
            }
        });

        card.setOnMouseExited((MouseEvent e) -> {
            if (card == selectedCard) {
                card.setStyle(SELECTED_STYLE);
            } else {
                card.setStyle(NORMAL_STYLE);
            }
        });

        card.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                selectCard(c, card);
                if (nameField != null) {
                    nameField.setText(c.getName());
                    nameField.requestFocus();
                    nameField.positionCaret(nameField.getText().length());
                }
                return;
            }
            if (card == selectedCard) {
                clearSelection();
            } else {
                selectCard(c, card);
            }
        });

        return card;
    }

    private void selectCard(Character character, Label card) {
        if (selectedCard != null && selectedCard != card) {
            selectedCard.setStyle(NORMAL_STYLE);
        }
        selectedCharacter = character;
        selectedCard = card;
        if (selectedCard != null) {
            selectedCard.setStyle(SELECTED_STYLE);
        }
        updateDeleteButtonState();
        updateDetailLabel();
    }

    private void clearSelection() {
        if (selectedCard != null) {
            selectedCard.setStyle(NORMAL_STYLE);
        }
        selectedCharacter = null;
        selectedCard = null;
        updateDeleteButtonState();
        updateDetailLabel();
    }

    private void resetForm() {
        if (nameField != null) {
            nameField.clear();
        }
        if (typeCombo != null && !typeCombo.getItems().isEmpty()) {
            typeCombo.getSelectionModel().selectFirst();
        }
        if (levelSpinner != null) {
            if (levelSpinner.getValueFactory() != null) {
                levelSpinner.getValueFactory().setValue(1);
            }
            if (levelSpinner.getEditor() != null) {
                levelSpinner.getEditor().setText("1");
            }
        }
        updateNameCounter("");
        updateSaveButtonState("");
    }

    private void showError(String text, Control source) {
        if (messageLabel != null) {
            messageLabel.setText(text);
            messageLabel.setStyle("-fx-text-fill: #d63031;");
        }
        if (source != null) {
            source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");
        }
    }

    private void showSuccess(String text) {
        if (messageLabel != null) {
            messageLabel.setText(text);
            messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
        }
    }

    private void clearMessage() {
        if (messageLabel != null) {
            messageLabel.setText(" ");
            messageLabel.setStyle("");
        }
        if (nameField != null) {
            nameField.setStyle("");
        }
        if (typeCombo != null) {
            typeCombo.setStyle("");
        }
        if (levelSpinner != null) {
            levelSpinner.setStyle("");
        }
    }
}