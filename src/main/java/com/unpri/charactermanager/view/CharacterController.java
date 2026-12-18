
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

public class CharacterController {

    @FXML private Label countLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private ComboBox<String> filterCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private Label nameCounter;
    @FXML private Button saveButton;
    @FXML private Button resetButton;
    @FXML private Button deleteButton;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;

    private CharacterManager manager;

    private Character selectedCharacter;
    private Label selectedCard;

    private static final String NORMAL_STYLE =
            "-fx-background-color: #dfe6e9;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;";

    private static final String HOVER_STYLE =
            "-fx-background-color: #b2bec3;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;";

    private static final String SELECTED_STYLE =
            "-fx-background-color: #74b9ff;"
            + "-fx-background-radius: 6;"
            + "-fx-padding: 8 12;"
            + "-fx-border-color: #0984e3;"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 6;";

    // =========================
    // INITIALIZE
    // =========================

    @FXML
    private void initialize() {

        typeCombo.getItems().setAll(CharacterType.values());
        typeCombo.getSelectionModel().selectFirst();

        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(
                        1, 99, 1
                )
        );

        levelSpinner.setEditable(true);

        filterCombo.getItems().clear();
        filterCombo.getItems().add("Semua Role");

        for (CharacterType type : CharacterType.values()) {
            filterCombo.getItems().add(type.name());
        }

        filterCombo.getSelectionModel().selectFirst();

        // ChangeListener untuk counter nama.
        nameField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    String name = newValue == null ? "" : newValue;

                    nameCounter.setText(name.length() + "/20");

                    saveButton.setDisable(name.trim().isEmpty());

                    // Menghapus pesan error saat pengguna mengetik.
                    clearMessage();
                }
        );

        saveButton.setDisable(true);
        deleteButton.setDisable(true);

        clearMessage();
    }

    // =========================
    // MENGHUBUNGKAN MODEL
    // =========================

    public void setManager(CharacterManager manager) {

        this.manager = manager;

        refreshList();
    }

    // =========================
    // SIMPAN KARAKTER
    // =========================

    @FXML
    private void handleSave() {

        clearMessage();

        if (manager == null) {
            showError("Model belum terhubung", nameField);
            return;
        }

        String name = nameField.getText() == null
                ? ""
                : nameField.getText().trim();

        String problem = validateName(name);

        if (problem != null) {
            showError(problem, nameField);
            nameField.requestFocus();
            return;
        }

        int level;

        try {

            levelSpinner.commitValue();

            String rawLevel =
                    levelSpinner.getEditor().getText().trim();

            level = Integer.parseInt(rawLevel);

        } catch (NumberFormatException ex) {

            showError("Level harus berupa angka", levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        if (level < 1 || level > 99) {
            showError("Level harus antara 1 sampai 99", levelSpinner);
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

            String error = ex.getMessage() == null
                    ? "Data karakter tidak valid"
                    : ex.getMessage();

            showError(error, nameField);
            return;
        }

        // Reset form setelah berhasil menyimpan.
        resetForm();

        clearSelection();

        showSuccess("Karakter berhasil disimpan: " + name);

        refreshList();

        nameField.requestFocus();
    }

    // =========================
    // RESET FORM
    // =========================

    @FXML
    private void handleReset() {

        resetForm();

        clearMessage();

        nameField.requestFocus();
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

    // =========================
    // KEYBOARD EVENT
    // =========================

    @FXML
    private void handleNameKey(KeyEvent event) {

        // Escape untuk mengosongkan form.
        if (event.getCode() == KeyCode.ESCAPE) {

            resetForm();

            clearMessage();

            nameField.requestFocus();

            event.consume();

        }

        // Mini-challenge: Ctrl + F menuju filter role.
        else if (event.isControlDown()
                && event.getCode() == KeyCode.F) {

            filterCombo.requestFocus();
            filterCombo.show();

            event.consume();
        }
    }

    // =========================
    // VALIDASI NAMA
    // =========================

    private String validateName(String name) {

        if (name == null || name.isEmpty()) {
            return "Nama wajib diisi";
        }

        if (name.length() < 3 || name.length() > 20) {
            return "Nama harus 3-20 karakter";
        }

        if (!name.matches("[A-Za-z ]+")) {
            return "Nama hanya boleh menggunakan huruf dan spasi";
        }

        if (manager != null && manager.isNameTaken(name)) {
            return "Nama sudah digunakan";
        }

        return null;
    }

    // =========================
    // FILTER ROLE
    // =========================

    @FXML
    private void handleFilter() {

        if (filterCombo == null || manager == null) {
            return;
        }

        // Pilihan lama dibersihkan agar tidak menunjuk
        // ke kartu yang sudah tidak ditampilkan.
        clearSelection();

        refreshList();
    }

    // =========================
    // REFRESH DAFTAR
    // =========================

    private void refreshList() {

        if (cardsBox == null) {
            return;
        }

        cardsBox.getChildren().clear();

        if (manager == null) {

            cardsBox.getChildren().add(
                    createEmptyLabel("Menunggu Model...")
            );

            setSummaryText(0, 0, "Menunggu Model");

            return;
        }

        List<Character> displayedCharacters;

        String selectedFilter = filterCombo == null
                ? "Semua Role"
                : filterCombo.getValue();

        if (selectedFilter == null
                || selectedFilter.equals("Semua Role")) {

            displayedCharacters = manager.getAllCharacters();

        } else {

            try {

                CharacterType selectedType =
                        CharacterType.valueOf(selectedFilter);

                // Pencarian role dilakukan oleh Model.
                displayedCharacters =
                        manager.findByType(selectedType);

            } catch (IllegalArgumentException ex) {

                displayedCharacters = manager.getAllCharacters();
            }
        }

        int total = manager.getTotalCharacters();

        if (displayedCharacters == null
                || displayedCharacters.isEmpty()) {

            cardsBox.getChildren().add(
                    createEmptyLabel(
                            "Tidak ada karakter pada filter ini"
                    )
            );

        } else {

            for (Character character : displayedCharacters) {

                if (character != null) {
                    cardsBox.getChildren().add(
                            createCard(character)
                    );
                }
            }
        }

        setSummaryText(
                displayedCharacters == null
                        ? 0 : displayedCharacters.size(),
                total,
                "Siap"
        );
    }

    // =========================
    // MEMBUAT KARTU
    // =========================

    private Label createCard(Character character) {

        String info = character.getName()
                + " | " + character.getType()
                + " | Lv." + character.getLevel()
                + " | HP:" + character.getHitPoints()
                + " | ATK:" + character.getAttackPower();

        Label card = new Label(info);

        card.setMaxWidth(Double.MAX_VALUE);

        card.setUserData(character);

        card.setStyle(NORMAL_STYLE);

        // Mouse entered.
        card.setOnMouseEntered(event -> {

            if (card != selectedCard) {
                card.setStyle(HOVER_STYLE);
            }
        });

        // Mouse exited.
        card.setOnMouseExited(event -> {

            if (card == selectedCard) {
                card.setStyle(SELECTED_STYLE);
            } else {
                card.setStyle(NORMAL_STYLE);
            }
        });

        // Mouse clicked.
        card.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {

                // Klik ganda memilih kartu dan menyalin nama.
                selectCard(character, card);

                nameField.setText(character.getName());

                nameField.requestFocus();

                nameField.positionCaret(
                        nameField.getText().length()
                );

            } else if (card == selectedCard) {

                // Klik sekali lagi membatalkan pilihan.
                clearSelection();

            } else {

                selectCard(character, card);
            }
        });

        return card;
    }

    // =========================
    // MEMILIH KARTU
    // =========================

    private void selectCard(Character character, Label card) {

        clearSelection();

        selectedCharacter = character;
        selectedCard = card;

        selectedCard.setStyle(SELECTED_STYLE);

        deleteButton.setDisable(false);

        statusLabel.setText(
                "Terpilih: " + character.getName()
                + " | Role: " + character.getType()
                + " | Level: " + character.getLevel()
        );
    }

    // =========================
    // MEMBATALKAN PILIHAN
    // =========================

    private void clearSelection() {

        if (selectedCard != null) {
            selectedCard.setStyle(NORMAL_STYLE);
        }

        selectedCard = null;
        selectedCharacter = null;

        if (deleteButton != null) {
            deleteButton.setDisable(true);
        }

        if (manager != null && statusLabel != null) {

            statusLabel.setText(
                    "Total: " + manager.getTotalCharacters()
                    + " karakter | Rata-rata Lv: "
                    + String.format(
                            Locale.US,
                            "%.1f",
                            manager.getAverageLevel()
                    )
                    + " | Siap"
            );
        }
    }

    // =========================
    // HAPUS KARAKTER
    // =========================

    @FXML
    private void handleDelete() {

        if (manager == null || selectedCharacter == null) {
            return;
        }

        String name = selectedCharacter.getName();

        // Controller meminta Model menghapus karakter.
        boolean removed = manager.removeCharacter(name);

        if (removed) {

            clearSelection();

            refreshList();

            showSuccess(
                    "Karakter berhasil dihapus: " + name
            );

        } else {

            showError(
                    "Karakter gagal dihapus atau tidak ditemukan",
                    deleteButton
            );
        }
    }

    // =========================
    // RINGKASAN
    // =========================

    private void setSummaryText(
            int displayed,
            int total,
            String stateText) {

        double average = manager == null
                ? 0.0
                : manager.getAverageLevel();

        String formattedAverage =
                String.format(Locale.US, "%.1f", average);

        if (countLabel != null) {
            countLabel.setText(
                    displayed + " dari " + total
            );
        }

        if (statusLabel != null) {

            statusLabel.setText(
                    "Total: " + total
                    + " karakter | Rata-rata Lv: "
                    + formattedAverage
                    + " | " + stateText
            );
        }
    }

    // =========================
    // LABEL KOSONG
    // =========================

    private Label createEmptyLabel(String text) {

        Label empty = new Label(text);

        empty.setStyle(
                "-fx-text-fill: #636e72;"
                + "-fx-font-style: italic;"
                + "-fx-padding: 12 4;"
        );

        return empty;
    }

    // =========================
    // PESAN ERROR
    // =========================

    private void showError(String text, Control source) {

        messageLabel.setText(text);

        messageLabel.setStyle(
                "-fx-text-fill: #d63031;"
        );

        if (source != null) {

            source.setStyle(
                    "-fx-border-color: #d63031;"
                    + "-fx-border-width: 2;"
            );
        }
    }

    // =========================
    // PESAN BERHASIL
    // =========================

    private void showSuccess(String text) {

        messageLabel.setText(text);

        messageLabel.setStyle(
                "-fx-text-fill: #0a8f6a;"
        );
    }

    // =========================
    // MEMBERSIHKAN PESAN
    // =========================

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

        if (deleteButton != null) {
            deleteButton.setStyle("");
        }
    }
}
