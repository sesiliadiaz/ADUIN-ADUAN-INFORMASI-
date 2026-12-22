
package com.aduin.view;

import com.aduin.service.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class AdminDashboard {

    private static final String NAVY = "#173B63";
    private static final String TEAL = "#2A9D8F";
    private static final String BACKGROUND = "#EAF1F7";
    private static final String TEXT = "#263445";

    private final Runnable onLogout;

    private final ObservableList<JsonObject> complaints =
            FXCollections.observableArrayList();

    private final ObservableList<JsonObject> officers =
            FXCollections.observableArrayList();

    private final Map<String, String> institutionNames =
            new HashMap<>();

    private Stage stage;
    private BorderPane root;

    private Label infoLabel;
    private Label totalValue;
    private Label pendingValue;
    private Label processValue;
    private Label completedValue;

    private TableView<JsonObject> complaintTable;
    private TableView<JsonObject> officerTable;

    public AdminDashboard(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public void show(Stage primaryStage) {

        stage = primaryStage;

        root = new BorderPane();
        root.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        root.setLeft(createSidebar());
        showDashboardPage();

        stage.setTitle("ADUIN - Dashboard Admin");
        stage.setScene(new Scene(root, 1100, 680));
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.show();

        loadComplaints();
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox sidebar = new VBox(20);

        sidebar.setPadding(new Insets(30, 20, 20, 20));
        sidebar.setPrefWidth(230);
        sidebar.setStyle(
                "-fx-background-color: " + NAVY + ";"
        );

        Label logo = new Label("ADUIN");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("Aduan & Informasi");
        subtitle.setTextFill(Color.web("#DCE8F5"));

        Separator separator = new Separator();

        Button dashboardButton = menuButton("Dashboard");
        dashboardButton.setOnAction(e -> {
            showDashboardPage();
            loadComplaints();
        });

        Button usersButton = menuButton("Manajemen Pengguna");
        usersButton.setOnAction(e -> {
            showUsersPage();
            loadOfficers();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutButton = menuButton("Logout");

        logoutButton.setOnAction(e -> {
            ApiClient.clearSession();
            onLogout.run();
        });

        sidebar.getChildren().addAll(
                logo,
                subtitle,
                separator,
                dashboardButton,
                usersButton,
                spacer,
                logoutButton
        );

        return sidebar;
    }

    private Button menuButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", 14));

        button.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-cursor: hand;"
                + "-fx-padding: 12;"
        );

        return button;
    }

    // ================= DASHBOARD PAGE =================

    private void showDashboardPage() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(30));

        Label title = new Label("Dashboard Admin");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Pantau seluruh pengaduan yang masuk ke ADUIN."
        );

        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web(TEXT));

        HBox cards = new HBox(15);

        totalValue = new Label("0");
        pendingValue = new Label("0");
        processValue = new Label("0");
        completedValue = new Label("0");

        cards.getChildren().addAll(
                createStatCard(
                        "Total Pengaduan", totalValue, NAVY
                ),
                createStatCard(
                        "Menunggu Verifikasi",
                        pendingValue,
                        "#D97706"
                ),
                createStatCard(
                        "Sedang Diproses",
                        processValue,
                        TEAL
                ),
                createStatCard(
                        "Selesai",
                        completedValue,
                        "#39845A"
                )
        );

        infoLabel = new Label("Memuat data pengaduan...");
        infoLabel.setTextFill(Color.web(TEXT));

        complaintTable = new TableView<>();
        complaintTable.setItems(complaints);

        complaintTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        TableColumn<JsonObject, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "id")
                )
        );

        TableColumn<JsonObject, String> titleColumn =
                new TableColumn<>("Judul Pengaduan");

        titleColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "title")
                )
        );

        TableColumn<JsonObject, String> categoryColumn =
                new TableColumn<>("Kategori");

        categoryColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "category_name")
                )
        );

        TableColumn<JsonObject, String> institutionColumn =
                new TableColumn<>("Instansi");

        institutionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "institution_name")
                )
        );

        TableColumn<JsonObject, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "status")
                )
        );

        TableColumn<JsonObject, String> dateColumn =
                new TableColumn<>("Tanggal");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "created_at")
                )
        );

        complaintTable.getColumns().addAll(
                idColumn,
                titleColumn,
                categoryColumn,
                institutionColumn,
                statusColumn,
                dateColumn
        );

        Button refreshButton = new Button("Muat Ulang Data");

        refreshButton.setStyle(
                "-fx-background-color: " + NAVY + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
                + "-fx-background-radius: 6;"
        );

        refreshButton.setOnAction(e -> loadComplaints());

        content.getChildren().addAll(
                title,
                subtitle,
                cards,
                infoLabel,
                complaintTable,
                refreshButton
        );

        VBox.setVgrow(complaintTable, Priority.ALWAYS);

        root.setCenter(content);
    }

    // ================= USER MANAGEMENT PAGE =================

    private void showUsersPage() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(30));

        Label title = new Label("Manajemen Pengguna");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Kelola akun petugas dan administrator ADUIN."
        );

        subtitle.setTextFill(Color.web(TEXT));

        Label description = new Label(
                "Daftar berikut menampilkan akun petugas (Officer)."
        );

        description.setTextFill(Color.web(TEXT));

        officerTable = new TableView<>();
        officerTable.setItems(officers);

        officerTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        TableColumn<JsonObject, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "id")
                )
        );

        TableColumn<JsonObject, String> nameColumn =
                new TableColumn<>("Nama");

        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "name")
                )
        );

        TableColumn<JsonObject, String> emailColumn =
                new TableColumn<>("Email");

        emailColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "email")
                )
        );

        TableColumn<JsonObject, String> institutionColumn =
                new TableColumn<>("Instansi");

        institutionColumn.setCellValueFactory(data -> {

            String institutionId = getValue(
                    data.getValue(),
                    "institution_id"
            );

            String institutionName =
                    institutionNames.getOrDefault(
                            institutionId,
                            "Instansi ID " + institutionId
                    );

            return new SimpleStringProperty(institutionName);
        });

        officerTable.getColumns().addAll(
                idColumn,
                nameColumn,
                emailColumn,
                institutionColumn
        );

        Button addButton = new Button("Tambah Pengguna");
        Button refreshButton = new Button("Muat Ulang");

        addButton.setStyle(
                "-fx-background-color: " + TEAL + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );

        refreshButton.setStyle(
                "-fx-background-color: " + NAVY + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );

        addButton.setOnAction(e -> showAddUserDialog());

        refreshButton.setOnAction(e -> loadOfficers());

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addButton, refreshButton);

        Label statusLabel = new Label(
                "Data petugas akan ditampilkan di tabel."
        );

        statusLabel.setTextFill(Color.web(TEXT));

        content.getChildren().addAll(
                title,
                subtitle,
                buttons,
                description,
                statusLabel,
                officerTable
        );

        VBox.setVgrow(officerTable, Priority.ALWAYS);

        root.setCenter(content);
    }

    // ================= LOAD OFFICERS =================

    private void loadOfficers() {

        if (officerTable == null) {
            return;
        }

        officers.clear();
        institutionNames.clear();

        try {

            // Ambil daftar instansi dari options.php
            HttpResponse<String> optionsResponse =
                    ApiClient.get("complaints/options.php");

            JsonObject optionsResult =
                    JsonParser.parseString(
                            optionsResponse.body()
                    ).getAsJsonObject();

            if (optionsResult.has("success")
                    && optionsResult.get("success").getAsBoolean()) {

                JsonObject data =
                        optionsResult.getAsJsonObject("data");

                JsonArray institutions =
                        data.getAsJsonArray("institutions");

                for (JsonElement element : institutions) {

                    JsonObject institution =
                            element.getAsJsonObject();

                    String id = getValue(institution, "id");

                    String name = getValue(
                            institution,
                            "institution_name"
                    );

                    institutionNames.put(id, name);
                }
            }

            // Ambil daftar petugas
            HttpResponse<String> response =
                    ApiClient.get("users/officers.php");

            JsonObject result =
                    JsonParser.parseString(
                            response.body()
                    ).getAsJsonObject();

            boolean success = result.has("success")
                    && result.get("success").getAsBoolean();

            if (!success) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal",
                        result.has("message")
                        ? result.get("message").getAsString()
                        : "Gagal mengambil daftar petugas."
                );

                return;
            }

            JsonArray data = result.getAsJsonArray("data");

            for (JsonElement element : data) {

                if (element.isJsonObject()) {
                    officers.add(element.getAsJsonObject());
                }
            }

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Koneksi Gagal",
                    "Tidak dapat mengambil daftar petugas.\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= ADD USER FORM =================

    private void showAddUserDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Tambah Pengguna");
        dialog.setHeaderText("Form Tambah Akun ADUIN");

        ButtonType saveButton = new ButtonType(
                "Simpan",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Masukkan nama lengkap");

        TextField emailField = new TextField();
        emailField.setPromptText("Masukkan email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Minimal 8 karakter");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("Officer", "Admin");
        roleCombo.setValue("Officer");
        roleCombo.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> institutionCombo = new ComboBox<>();
        institutionCombo.setPromptText("Pilih instansi");
        institutionCombo.setMaxWidth(Double.MAX_VALUE);

        Map<String, String> institutionIds =
                new HashMap<>();

        loadInstitutionChoices(
                institutionCombo,
                institutionIds
        );

        institutionCombo.setDisable(false);

        roleCombo.setOnAction(e -> {

            boolean isOfficer =
                    "Officer".equals(roleCombo.getValue());

            institutionCombo.setDisable(!isOfficer);

            if (!isOfficer) {
                institutionCombo.setValue(null);
            }
        });

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.add(new Label("Nama"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Email"), 0, 1);
        grid.add(emailField, 1, 1);

        grid.add(new Label("Password"), 0, 2);
        grid.add(passwordField, 1, 2);

        grid.add(new Label("Role"), 0, 3);
        grid.add(roleCombo, 1, 3);

        grid.add(new Label("Instansi"), 0, 4);
        grid.add(institutionCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().setMinWidth(430);

        dialog.setResultConverter(button -> {

            if (button == saveButton) {
                return saveButton;
            }

            return button;
        });

        dialog.showAndWait().ifPresent(button -> {

            if (button == saveButton) {

                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = passwordField.getText();
                String role = roleCombo.getValue();

                if (name.isEmpty()
                        || email.isEmpty()
                        || password.isEmpty()) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Validasi",
                            "Semua kolom wajib diisi."
                    );

                    return;
                }

                if (password.length() < 8) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Password Tidak Valid",
                            "Password minimal 8 karakter."
                    );

                    return;
                }

                Map<String, String> fields = new HashMap<>();

                fields.put("name", name);
                fields.put("email", email);
                fields.put("password", password);
                fields.put("role", role);

                if ("Officer".equals(role)) {

                    String selectedInstitution =
                            institutionCombo.getValue();

                    if (selectedInstitution == null) {

                        showAlert(
                                Alert.AlertType.WARNING,
                                "Validasi",
                                "Pilih instansi untuk petugas."
                        );

                        return;
                    }

                    String institutionId =
                            institutionIds.get(selectedInstitution);

                    if (institutionId == null) {

                        showAlert(
                                Alert.AlertType.WARNING,
                                "Validasi",
                                "Instansi tidak valid."
                        );

                        return;
                    }

                    fields.put("institution_id", institutionId);
                }

                createUser(fields);
            }
        });
    }

    // ================= LOAD INSTITUTION OPTIONS =================

    private void loadInstitutionChoices(
            ComboBox<String> combo,
            Map<String, String> institutionIds) {

        combo.getItems().clear();
        institutionIds.clear();

        try {

            HttpResponse<String> response =
                    ApiClient.get("complaints/options.php");

            JsonObject result =
                    JsonParser.parseString(
                            response.body()
                    ).getAsJsonObject();

            if (!result.has("success")
                    || !result.get("success").getAsBoolean()) {
                return;
            }

            JsonObject data = result.getAsJsonObject("data");

            JsonArray institutions =
                    data.getAsJsonArray("institutions");

            for (JsonElement element : institutions) {

                JsonObject institution =
                        element.getAsJsonObject();

                String id = getValue(institution, "id");

                String name = getValue(
                        institution,
                        "institution_name"
                );

                combo.getItems().add(name);
                institutionIds.put(name, id);
            }

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Gagal Memuat Instansi",
                    ex.getMessage()
            );
        }
    }

    // ================= CREATE USER =================

    private void createUser(Map<String, String> fields) {

        try {

            HttpResponse<String> response =
                    ApiClient.postMultipart(
                            "users/create.php",
                            fields
                    );

            JsonObject result =
                    JsonParser.parseString(
                            response.body()
                    ).getAsJsonObject();

            boolean success = result.has("success")
                    && result.get("success").getAsBoolean();

            String message = result.has("message")
                    ? result.get("message").getAsString()
                    : "Terjadi kesalahan.";

            if (success) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Berhasil",
                        message
                );

                loadOfficers();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal Menambahkan Pengguna",
                        message
                );
            }

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Koneksi Gagal",
                    ex.getMessage()
            );
        }
    }

    // ================= STATISTIC CARD =================

    private VBox createStatCard(
            String title,
            Label value,
            String color) {

        VBox card = new VBox(8);

        card.setPadding(new Insets(16));
        card.setMinWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #E0E6ED;"
                + "-fx-border-radius: 10;"
        );

        Label heading = new Label(title);

        heading.setFont(Font.font("Arial", 12));
        heading.setTextFill(Color.web(TEXT));

        value.setFont(
                Font.font("Arial", FontWeight.BOLD, 25)
        );

        value.setTextFill(Color.web(color));

        card.getChildren().addAll(heading, value);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // ================= LOAD COMPLAINTS =================

    private void loadComplaints() {

        if (infoLabel == null || complaintTable == null) {
            return;
        }

        infoLabel.setText("Memuat data pengaduan...");
        complaints.clear();

        try {

            HttpResponse<String> response =
                    ApiClient.get(
                            "complaints/list.php?page=1&per_page=50"
                    );

            JsonObject result =
                    JsonParser.parseString(
                            response.body()
                    ).getAsJsonObject();

            if (!result.has("success")
                    || !result.get("success").getAsBoolean()) {

                infoLabel.setText(
                        "Gagal mengambil data pengaduan."
                );

                return;
            }

            JsonObject data = result.getAsJsonObject("data");

            JsonArray items = extractComplaintArray(data);

            if (items == null) {

                infoLabel.setText(
                        "Format data pengaduan tidak dikenali."
                );

                return;
            }

            int pending = 0;
            int processing = 0;
            int completed = 0;

            for (JsonElement element : items) {

                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject complaint = element.getAsJsonObject();

                complaints.add(complaint);

                String status = getValue(
                        complaint,
                        "status"
                );

                if ("MENUNGGU_VERIFIKASI".equals(status)) {
                    pending++;
                }

                if ("SEDANG_DIPROSES".equals(status)
                        || "MENUNGGU_TINDAK_LANJUT".equals(status)
                        || "MENUNGGU_KONFIRMASI".equals(status)) {
                    processing++;
                }

                if ("SELESAI".equals(status)) {
                    completed++;
                }
            }

            totalValue.setText(
                    String.valueOf(complaints.size())
            );

            pendingValue.setText(
                    String.valueOf(pending)
            );

            processValue.setText(
                    String.valueOf(processing)
            );

            completedValue.setText(
                    String.valueOf(completed)
            );

            infoLabel.setText(
                    "Total pengaduan yang ditampilkan: "
                    + complaints.size()
            );

        } catch (Exception ex) {

            infoLabel.setText(
                    "Koneksi gagal: " + ex.getMessage()
            );
        }
    }

    private JsonArray extractComplaintArray(JsonObject data) {

        if (data == null) {
            return null;
        }

        String[] keys = {
            "items",
            "complaints",
            "results",
            "data"
        };

        for (String key : keys) {

            if (data.has(key)
                    && data.get(key).isJsonArray()) {

                return data.getAsJsonArray(key);
            }
        }

        return null;
    }

    // ================= HELPER =================

    private String getValue(JsonObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {

            return "-";
        }

        try {
            return object.get(key).getAsString();

        } catch (Exception ex) {
            return "-";
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
