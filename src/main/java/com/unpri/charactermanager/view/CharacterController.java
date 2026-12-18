package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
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
import javafx.scene.layout.VBox;

/**
 * Controller untuk CharacterView.fxml: mengatur alur View dan Model tanpa menaruh aturan bisnis di View.
 */
public class CharacterController {

    @FXML private Label countLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private Button resetButton;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;

    private CharacterManager manager;

    /** Dipanggil otomatis oleh FXMLLoader setelah seluruh field @FXML terisi. */
    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());
        typeCombo.getSelectionModel().selectFirst();

        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));
        levelSpinner.setEditable(true);

        clearMessage();
        refreshList();
    }

    /** Dipanggil oleh Application setelah FXML dimuat untuk menyerahkan instance Model. */
    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    /** Dipanggil dari onAction="#handleSave" pada nameField atau tombol Simpan. */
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

    /** Dipanggil dari onAction="#handleReset" pada tombol Reset untuk mengosongkan form dan pesan. */
    @FXML
    private void handleReset() {
        resetForm();
        clearMessage();
        if (nameField != null) {
            nameField.requestFocus();
        }
    }

    /** Memeriksa bentuk dasar nama dan keunikannya di Model; mengembalikan null jika valid. */
    private String validateName(String name) {
        if (name.isEmpty()) {
            return "Nama wajib diisi";
        }
        if (name.length() < 3 || name.length() > 20) {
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

    /** Menggambar ulang daftar kartu karakter dari data Model serta memperbarui label ringkasan. */
    private void refreshList() {
        if (cardsBox == null) {
            return;
        }

        cardsBox.getChildren().clear();

        if (manager == null) {
            cardsBox.getChildren().add(createEmptyLabel("Belum ada karakter tersimpan"));
            setSummaryText(0, "Menunggu Model");
            return;
        }

        List<Character> characters = manager.getAllCharacters();
        if (characters == null || characters.isEmpty()) {
            cardsBox.getChildren().add(createEmptyLabel("Belum ada karakter tersimpan"));
        } else {
            for (Character c : characters) {
                if (c != null) {
                    cardsBox.getChildren().add(createCard(c));
                }
            }
        }

        int total = manager.getTotalCharacters();
        setSummaryText(total, "Siap");
    }

    private Label createEmptyLabel(String text) {
        Label empty = new Label(text);
        empty.setStyle("-fx-text-fill: #636e72; -fx-font-style: italic; -fx-padding: 12 4;");
        return empty;
    }

    private void setSummaryText(int total, String stateText) {
        double avgLevel = (manager != null) ? manager.getAverageLevel() : 0.0;
        String avgFormatted = String.format(Locale.US, "%.1f", avgLevel);

        if (countLabel != null) {
            countLabel.setText(total + " karakter");
        }
        if (statusLabel != null) {
            statusLabel.setText("Total: " + total + " karakter  |  Rata-rata Lv: " + avgFormatted + "  |  " + stateText);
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
        card.setStyle(
                "-fx-background-color: #dfe6e9;"
                + "-fx-background-radius: 6;"
                + "-fx-padding: 8 12;"
        );
        return card;
    }

    private void resetForm() {
        nameField.clear();
        typeCombo.getSelectionModel().selectFirst();
        if (levelSpinner.getValueFactory() != null) {
            levelSpinner.getValueFactory().setValue(1);
        }
        if (levelSpinner.getEditor() != null) {
            levelSpinner.getEditor().setText("1");
        }
    }

    private void showError(String text, Control source) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #d63031;");
        if (source != null) {
            source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");
        }
    }

    private void showSuccess(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
    }

    private void clearMessage() {
        messageLabel.setText(" ");
        messageLabel.setStyle("");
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