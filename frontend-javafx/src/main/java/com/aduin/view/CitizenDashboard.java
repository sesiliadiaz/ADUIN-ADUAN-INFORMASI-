
package com.aduin.view;

import com.aduin.service.ApiClient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.http.HttpResponse;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class CitizenDashboard {

    private final Runnable onLogout;

    public CitizenDashboard() {
        this(() -> {});
    }

    public CitizenDashboard(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    private final String NAVY = "#173B63";
    private final String TEAL = "#2A9D8F";
    private final String TEXT = "#263445";

    private Stage stage;
    private BorderPane root;
    private VBox content;
    private final List<Button> navigationButtons = new ArrayList<>();
    private Button selectedNavigationButton;

    // ================= SHOW =================

    public void show(Stage stage) {

        this.stage = stage;

        root = new BorderPane();
        root.setLeft(createSidebar());
        root.setTop(createHeader());
        root.setStyle("-fx-background-color: #F1F5F8;");

        showDashboard();

        Scene scene = new Scene(root, 1200, 780);

        stage.setTitle("ADUIN - Dashboard Masyarakat");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.centerOnScreen();
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox sidebar = new VBox(13);
        sidebar.setPadding(new Insets(28, 16, 24, 16));
        sidebar.setPrefWidth(252);
        sidebar.setMinWidth(252);
        sidebar.setMaxWidth(252);
        sidebar.setStyle(
            "-fx-background-color: linear-gradient(to bottom, "
            + "#173B63 0%, #164F6B 57%, #167C82 100%);"
        );

        Label logo = new Label("◈  ADUIN");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("Aduan & Informasi");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#DCE8F5"));
        VBox brand = new VBox(2, logo, subtitle);
        brand.setPadding(new Insets(2, 0, 20, 2));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        navigationButtons.clear();
        Button dashboardBtn = menuButton("▦", "Dashboard");
        Button createBtn = menuButton("＋", "Ajukan Pengaduan");
        Button listBtn = menuButton("▱", "Pengaduan Saya");
        Button evidenceBtn = menuButton("⇧", "Upload Bukti");
        Button trackingBtn = menuButton("⌖", "Tracking Status");
        Button confirmBtn = menuButton("◉", "Konfirmasi Penyelesaian");
        Button logoutBtn = menuButton("↪", "Logout");
        selectedNavigationButton = dashboardBtn;
        navigationButtons.forEach(this::styleNavigationButton);

        dashboardBtn.setOnAction(event -> {
            selectNavigationButton(dashboardBtn);
            showDashboard();
        });
        createBtn.setOnAction(event -> {
            selectNavigationButton(createBtn);
            showComplaintForm();
        });
        listBtn.setOnAction(event -> {
            selectNavigationButton(listBtn);
            showMyComplaints();
        });
        evidenceBtn.setOnAction(event -> {
            selectNavigationButton(evidenceBtn);
            showEvidenceUpload();
        });
        trackingBtn.setOnAction(event -> {
            selectNavigationButton(trackingBtn);
            showTracking();
        });
        confirmBtn.setOnAction(event -> {
            selectNavigationButton(confirmBtn);
            showConfirmation();
        });
        logoutBtn.setOnAction(event -> logout());

        sidebar.getChildren().addAll(
            brand, new Separator(),
            dashboardBtn, createBtn, listBtn, evidenceBtn,
            trackingBtn, confirmBtn, spacer, logoutBtn
        );

        return sidebar;
    }

    private Button menuButton(String icon, String text) {

        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPrefHeight(46);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", 14));
        button.setUserData(text);
        navigationButtons.add(button);
        styleNavigationButton(button);

        button.setOnMouseEntered(event ->
            styleNavigationButton(button, true)
        );

        button.setOnMouseExited(event ->
            styleNavigationButton(button)
        );

        return button;
    }

    private void selectNavigationButton(Button selected) {
        selectedNavigationButton = selected;
        navigationButtons.forEach(this::styleNavigationButton);
    }

    private void styleNavigationButton(Button button) {
        styleNavigationButton(button, false);
    }

    private void styleNavigationButton(Button button, boolean hovered) {
        boolean selected = button == selectedNavigationButton;
        String background = selected
            ? "#20A99F"
            : hovered ? "rgba(255,255,255,0.12)" : "transparent";
        button.setStyle(
            "-fx-background-color: " + background + ";"
            + "-fx-text-fill: #F4FBFD;"
            + "-fx-background-radius: 10;"
            + "-fx-cursor: hand;"
            + "-fx-padding: 10 13 10 13;"
            + (selected
                ? "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 8, 0, 0, 3);"
                : "")
        );
    }

    // ================= HEADER =================

    private HBox createHeader() {

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_RIGHT);
        header.setPadding(new Insets(14, 30, 14, 30));
        header.setStyle(
            "-fx-background-color: white;"
            + "-fx-border-color: transparent transparent #E4E9ED transparent;"
        );

        Label userIcon = new Label("♙");
        userIcon.setFont(Font.font("Arial", 20));
        userIcon.setTextFill(Color.web("#526678"));
        Label role = new Label("Masyarakat  |  Citizen");
        role.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        role.setTextFill(Color.web(NAVY));

        Label dropdown = new Label("⌄");
        dropdown.setFont(Font.font("Arial", 17));
        dropdown.setTextFill(Color.web("#71808D"));
        header.setSpacing(10);
        header.getChildren().addAll(userIcon, role, dropdown);

        return header;
    }

    // ================= CONTENT =================

    private void setContent(String title, String subtitle) {

        content = new VBox(18);
        content.setMaxWidth(Double.MAX_VALUE);
        content.setFillWidth(true);
        content.setPadding(new Insets(32, 34, 36, 34));
        content.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, "
            + "#F5F8FA, #EDF3F7);"
        );

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        heading.setTextFill(Color.web("#142C43"));

        Label description = new Label(subtitle);
        description.setFont(Font.font("Arial", 16));
        description.setTextFill(Color.web("#657583"));

        // Judul dan deskripsi ditampilkan tanpa welcome banner.
        content.getChildren().addAll(heading, description);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle(
            "-fx-background: linear-gradient(to bottom right, #F5F8FA, #EDF3F7);"
            + "-fx-background-color: linear-gradient(to bottom right, #F5F8FA, #EDF3F7);"
            + "-fx-border-color: transparent;"
        );

        // Pastikan kanvas halaman memenuhi tinggi area kerja yang tersedia,
        // meskipun isi formulir lebih pendek daripada tinggi jendela.
        scroll.viewportBoundsProperty().addListener((observable, oldBounds, newBounds) -> {
            content.setMinHeight(newBounds.getHeight());
        });

        root.setCenter(scroll);
    }

    // ================= JSON HELPER =================

    private String getJsonValue(JsonObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {
            return "-";
        }

        return object.get(key).getAsString();
    }

    private JsonObject getApiData(String body, int statusCode)
            throws Exception {

        JsonObject result =
            JsonParser.parseString(body).getAsJsonObject();

        if (statusCode < 200 || statusCode >= 300
                || !result.get("success").getAsBoolean()) {

            throw new Exception(
                result.has("message")
                ? result.get("message").getAsString()
                : "Permintaan ke server gagal."
            );
        }

        return result.getAsJsonObject("data");
    }

    // ================= API DAFTAR PENGADUAN =================

    private List<JsonObject> fetchAllComplaints() throws Exception {

        List<JsonObject> complaints = new ArrayList<>();

        int page = 1;
        int totalPages = 1;

        do {

            String endpoint =
                "complaints/list.php?page=" + page + "&per_page=50";

            HttpResponse<String> response = ApiClient.get(endpoint);

            JsonObject data =
                getApiData(response.body(), response.statusCode());

            JsonArray items = data.getAsJsonArray("items");

            for (JsonElement item : items) {
                complaints.add(item.getAsJsonObject());
            }

            JsonObject pagination =
                data.getAsJsonObject("pagination");

            totalPages =
                pagination.get("total_pages").getAsInt();

            page++;

        } while (page <= totalPages);

        return complaints;
    }

    // ================= DASHBOARD =================

    private void showDashboard() {

        setContent(
            "Selamat Datang di ADUIN!",
            "Pantau dan kelola pengaduan Anda melalui satu platform."
        );

        Label loading = new Label("Memuat data pengaduan...");
        content.getChildren().add(loading);

        Task<List<JsonObject>> task = new Task<>() {

            @Override
            protected List<JsonObject> call() throws Exception {
                return fetchAllComplaints();
            }
        };

        task.setOnSucceeded(event -> {

            List<JsonObject> complaints = task.getValue();

            content.getChildren().remove(loading);

            int processing = 0;
            int completed = 0;
            int rejected = 0;

            for (JsonObject complaint : complaints) {

                String status = getJsonValue(complaint, "status");

                switch (status) {
                    case "SEDANG_DIPROSES" -> processing++;
                    case "SELESAI" -> completed++;
                    case "DITOLAK" -> rejected++;
                }
            }

            HBox cards = new HBox(15);

            cards.getChildren().addAll(
                createStatCard(
                    "Total Pengaduan",
                    String.valueOf(complaints.size()), NAVY
                ),
                createStatCard(
                    "Sedang Diproses",
                    String.valueOf(processing), "#D69B36"
                ),
                createStatCard(
                    "Selesai",
                    String.valueOf(completed), TEAL
                ),
                createStatCard(
                    "Ditolak",
                    String.valueOf(rejected), "#C65B5B"
                )
            );

            Label quickTitle = sectionTitle("Menu Utama");

            HBox quickMenus = new HBox(15);

            Button createButton =
                actionButton("Ajukan Pengaduan", TEAL);

            Button listButton =
                actionButton("Lihat Pengaduan Saya", NAVY);

            createButton.setOnAction(e -> showComplaintForm());
            listButton.setOnAction(e -> showMyComplaints());

            quickMenus.getChildren().addAll(
                createButton, listButton
            );

            Label recentTitle =
                sectionTitle("Pengaduan Terbaru");

            VBox recent = new VBox(12);

            int limit = Math.min(3, complaints.size());

            for (int i = 0; i < limit; i++) {

                JsonObject complaint = complaints.get(i);

                recent.getChildren().add(
                    createComplaintCard(complaint)
                );
            }

            if (complaints.isEmpty()) {
                recent.getChildren().add(
                    new Label("Belum ada pengaduan yang Anda buat.")
                );
            }

            content.getChildren().addAll(
                cards, quickTitle, quickMenus,
                recentTitle, recent
            );
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat data: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= STAT CARD =================

    private VBox createStatCard(
        String title, String value, String color
    ) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(20, 18, 18, 20));
        card.setMinWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(120);

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 13;"
                + "-fx-border-color: #E1E7EB;"
                + "-fx-border-radius: 13;"
                + "-fx-effect: dropshadow(gaussian, rgba(32,52,68,0.08), "
                + "8, 0.12, 0, 2);"
        );

        Label number = new Label(value);
        number.setFont(Font.font("Arial", FontWeight.BOLD, 34));
        number.setTextFill(Color.web(color));

        // Ikon mengikuti gaya kartu statistik pada Dashboard Warga.
        String iconText = switch (title) {
            case "Total Pengaduan" -> "▱";
            case "Sedang Diproses" -> "◷";
            case "Selesai" -> "✓";
            default -> "⊗";
        };

        Label icon = new Label(iconText);
        icon.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        icon.setTextFill(Color.web(color));
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(42, 42);
        icon.setStyle(
                "-fx-background-color: " + iconBackground(color) + ";"
                + "-fx-background-radius: 11;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox valueRow = new HBox(number, spacer, icon);
        valueRow.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(title);
        name.setFont(Font.font("Arial", 14));
        name.setTextFill(Color.web(TEXT));

        card.getChildren().addAll(valueRow, name);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private String iconBackground(String color) {
        return switch (color) {
            case "#D69B36" -> "#FFF3D7";
            case "#2A9D8F" -> "#DFF4EC";
            case "#C65B5B" -> "#FCE6E6";
            default -> "#E4F0F8";
        };
    }

    // ================= COMPLAINT CARD =================

    private VBox createComplaintCard(JsonObject complaint) {

        VBox card = new VBox(7);
        card.setPadding(new Insets(18, 20, 18, 20));

        card.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 13;"
            + "-fx-border-color: #E1E7EB;"
            + "-fx-border-radius: 13;"
            + "-fx-effect: dropshadow(gaussian, rgba(32,52,68,0.07), "
            + "7, 0.12, 0, 2);"
        );

        Label complaintTitle = new Label(
            getJsonValue(complaint, "title")
        );
        complaintTitle.setFont(
            Font.font("Arial", FontWeight.BOLD, 16)
        );
        complaintTitle.setTextFill(Color.web("#1D3042"));
        complaintTitle.setWrapText(true);

        String status = getJsonValue(complaint, "status");
        Label statusLabel = new Label(status);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusLabel.setTextFill(Color.web(statusTextColor(status)));
        statusLabel.setPadding(new Insets(5, 10, 5, 10));
        statusLabel.setStyle(
            "-fx-background-color: " + statusBackground(status) + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + statusBorder(status) + ";"
            + "-fx-border-radius: 12;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox titleRow = new HBox(12, complaintTitle, spacer, statusLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(complaintTitle, Priority.ALWAYS);

        Label categoryLabel = new Label(
            "⚒  Kategori: " + getJsonValue(complaint, "category_name")
        );
        categoryLabel.setFont(Font.font("Arial", 14));
        categoryLabel.setTextFill(Color.web("#667581"));

        int complaintId = complaint.get("id").getAsInt();
        Label codeLabel = new Label(
            "▣  ADU-" + String.format("%03d", complaintId)
        );
        codeLabel.setFont(Font.font("Arial", 13));
        codeLabel.setTextFill(Color.web("#75838E"));

        card.getChildren().addAll(titleRow, categoryLabel, codeLabel);

        return card;
    }

    private String statusTextColor(String status) {
        return switch (status) {
            case "SELESAI" -> "#23745E";
            case "DITOLAK" -> "#A84444";
            case "SEDANG_DIPROSES", "MENUNGGU_TINDAK_LANJUT" -> "#94631F";
            default -> "#80612A";
        };
    }

    private String statusBackground(String status) {
        return switch (status) {
            case "SELESAI" -> "#E0F4E9";
            case "DITOLAK" -> "#FCE7E7";
            case "SEDANG_DIPROSES", "MENUNGGU_TINDAK_LANJUT" -> "#FFF0D7";
            default -> "#FFF3D2";
        };
    }

    private String statusBorder(String status) {
        return switch (status) {
            case "SELESAI" -> "#BCE4CB";
            case "DITOLAK" -> "#F0CACA";
            case "SEDANG_DIPROSES", "MENUNGGU_TINDAK_LANJUT" -> "#ECD7AE";
            default -> "#EBD89D";
        };
    }

    // ================= FORM PENGADUAN =================

    private void showComplaintForm() {

        setContent(
            "Ajukan Pengaduan",
            "Isi informasi pengaduan yang ingin Anda sampaikan."
        );

        Label loading =
            new Label("Memuat kategori dan instansi...");

        content.getChildren().add(loading);

        Task<JsonObject> task = new Task<>() {

            @Override
            protected JsonObject call() throws Exception {

                HttpResponse<String> response =
                    ApiClient.get("complaints/options.php");

                return getApiData(
                    response.body(), response.statusCode()
                );
            }
        };

        task.setOnSucceeded(event -> {

            content.getChildren().remove(loading);

            JsonObject data = task.getValue();

            JsonArray categories =
                data.getAsJsonArray("categories");

            JsonArray institutions =
                data.getAsJsonArray("institutions");

            ComboBox<JsonObject> categoryBox = new ComboBox<>();
            ComboBox<JsonObject> institutionBox = new ComboBox<>();

            for (JsonElement item : categories) {
                categoryBox.getItems().add(item.getAsJsonObject());
            }

            for (JsonElement item : institutions) {
                institutionBox.getItems().add(item.getAsJsonObject());
            }

            categoryBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(JsonObject item) {
                    return item == null ? ""
                        : getJsonValue(item, "category_name");
                }

                @Override
                public JsonObject fromString(String value) {
                    return null;
                }
            });

            institutionBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(JsonObject item) {
                    return item == null ? ""
                        : getJsonValue(item, "institution_name");
                }

                @Override
                public JsonObject fromString(String value) {
                    return null;
                }
            });

            categoryBox.setPromptText("Pilih kategori");
            institutionBox.setPromptText("Pilih instansi");

            categoryBox.setMaxWidth(Double.MAX_VALUE);
            institutionBox.setMaxWidth(Double.MAX_VALUE);

            TextField titleField = new TextField();
            titleField.setPromptText("Masukkan judul pengaduan");
            titleField.setMaxWidth(Double.MAX_VALUE);

            TextField locationField = new TextField();
            locationField.setPromptText("Masukkan lokasi kejadian");
            locationField.setMaxWidth(Double.MAX_VALUE);

            TextArea descriptionField = new TextArea();
            descriptionField.setMaxWidth(Double.MAX_VALUE);
            descriptionField.setPromptText(
                "Jelaskan pengaduan Anda..."
            );
            descriptionField.setPrefRowCount(5);
            descriptionField.setWrapText(true);

            Label info = new Label(
                "Judul minimal 5 karakter dan deskripsi minimal 20 karakter."
            );

            info.setWrapText(true);
            info.setTextFill(Color.web("#778494"));

            List<Path> selectedEvidence = new ArrayList<>();
            Label evidenceLabel = new Label("Belum ada bukti dipilih.");
            evidenceLabel.setWrapText(true);
            Button evidenceButton = new Button("Pilih Bukti (maks. 5 file)");
            evidenceButton.setOnAction(
                e -> chooseEvidenceFiles(selectedEvidence, evidenceLabel)
            );

            Button submitButton =
                actionButton("Kirim Pengaduan", TEAL);

            submitButton.setOnAction(eventSubmit -> {

                String title = titleField.getText().trim();
                String location = locationField.getText().trim();
                String description = descriptionField.getText().trim();

                if (title.length() < 5 || title.length() > 150) {
                    showAlert(
                        "Peringatan",
                        "Judul harus terdiri dari 5 sampai 150 karakter."
                    );
                    return;
                }

                if (categoryBox.getValue() == null) {
                    showAlert("Peringatan", "Pilih kategori pengaduan.");
                    return;
                }

                if (institutionBox.getValue() == null) {
                    showAlert("Peringatan", "Pilih instansi tujuan.");
                    return;
                }

                if (description.length() < 20
                        || description.length() > 5000) {
                    showAlert(
                        "Peringatan",
                        "Deskripsi harus terdiri dari 20 sampai 5000 karakter."
                    );
                    return;
                }

                if (location.isEmpty() || location.length() > 255) {
                    showAlert(
                        "Peringatan",
                        "Lokasi wajib diisi dan maksimal 255 karakter."
                    );
                    return;
                }

                int categoryId = categoryBox.getValue()
                    .get("id").getAsInt();

                int institutionId = institutionBox.getValue()
                    .get("id").getAsInt();

                submitComplaint(
                    title, description, categoryId,
                    institutionId, location, selectedEvidence, submitButton
                );
            });

            VBox form = createFormContainer();

            form.getChildren().addAll(
                formLabel("Judul Pengaduan"),
                titleField,
                formLabel("Kategori"),
                categoryBox,
                formLabel("Instansi Tujuan"),
                institutionBox,
                formLabel("Lokasi"),
                locationField,
                formLabel("Deskripsi Pengaduan"),
                descriptionField,
                formLabel("Bukti Pendukung (opsional)"),
                evidenceButton,
                evidenceLabel,
                info,
                submitButton
            );

            content.getChildren().add(form);
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat pilihan: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= SUBMIT PENGADUAN =================

    private void submitComplaint(
        String title,
        String description,
        int categoryId,
        int institutionId,
        String location,
        List<Path> evidence,
        Button submitButton
    ) {

        submitButton.setDisable(true);
        submitButton.setText("Mengirim...");

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                Map<String, String> fields = new HashMap<>();

                fields.put("title", title);
                fields.put("description", description);
                fields.put("category_id", String.valueOf(categoryId));
                fields.put("institution_id", String.valueOf(institutionId));
                fields.put("location", location);

                HttpResponse<String> response =
                    ApiClient.postMultipart(
                        "complaints/create.php", fields, evidence
                    );

                JsonObject result =
                    JsonParser.parseString(response.body()).getAsJsonObject();

                if (response.statusCode() != 201
                        || !result.get("success").getAsBoolean()) {

                    throw new Exception(
                        result.has("message")
                        ? result.get("message").getAsString()
                        : "Pengaduan gagal dikirim."
                    );
                }

                return result.get("message").getAsString();
            }
        };

        task.setOnSucceeded(event -> {

            submitButton.setDisable(false);
            submitButton.setText("Kirim Pengaduan");

            showAlert(
                "Pengaduan Berhasil",
                task.getValue()
            );

            showDashboard();
        });

        task.setOnFailed(event -> {

            submitButton.setDisable(false);
            submitButton.setText("Kirim Pengaduan");

            showAlert(
                "Pengiriman Gagal",
                task.getException().getMessage()
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= PENGADUAN SAYA =================

    private void showMyComplaints() {

        setContent(
            "Pengaduan Saya",
            "Daftar pengaduan yang pernah Anda sampaikan."
        );

        Label loading =
            new Label("Memuat daftar pengaduan...");

        content.getChildren().add(loading);

        Task<List<JsonObject>> task = new Task<>() {

            @Override
            protected List<JsonObject> call() throws Exception {
                return fetchAllComplaints();
            }
        };

        task.setOnSucceeded(event -> {

            List<JsonObject> complaints = task.getValue();

            content.getChildren().remove(loading);

            if (complaints.isEmpty()) {
                content.getChildren().add(
                    new Label("Anda belum memiliki pengaduan.")
                );
                return;
            }

            for (JsonObject complaint : complaints) {

                content.getChildren().add(
                    createComplaintCard(complaint)
                );
            }
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat pengaduan: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= UNGGAH BUKTI =================

    private void showEvidenceUpload() {
        setContent(
            "Upload Bukti Pengaduan",
            "Tambahkan bukti pada pengaduan yang masih dapat diperbarui."
        );

        Label loading = new Label("Memuat daftar pengaduan...");
        content.getChildren().add(loading);

        Task<List<JsonObject>> task = new Task<>() {
            @Override
            protected List<JsonObject> call() throws Exception {
                return fetchAllComplaints();
            }
        };

        task.setOnSucceeded(event -> {
            content.getChildren().remove(loading);
            List<JsonObject> complaints = task.getValue();
            if (complaints.isEmpty()) {
                content.getChildren().add(
                    new Label("Buat pengaduan sebelum mengunggah bukti.")
                );
                return;
            }

            ComboBox<JsonObject> complaintBox = new ComboBox<>();
            complaintBox.getItems().addAll(complaints);
            complaintBox.setMaxWidth(650);
            complaintBox.setPromptText("Pilih pengaduan");
            complaintBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(JsonObject complaint) {
                    return complaint == null ? ""
                        : "#" + getJsonValue(complaint, "id") + " - "
                            + getJsonValue(complaint, "title");
                }

                @Override
                public JsonObject fromString(String value) {
                    return null;
                }
            });

            List<Path> evidence = new ArrayList<>();
            Label evidenceLabel = new Label("Belum ada bukti dipilih.");
            evidenceLabel.setWrapText(true);
            Button chooseButton = new Button("Pilih Bukti (maks. 5 file)");
            chooseButton.setOnAction(
                e -> chooseEvidenceFiles(evidence, evidenceLabel)
            );

            Button uploadButton = actionButton("Unggah Bukti", TEAL);
            uploadButton.setOnAction(e -> {
                if (complaintBox.getValue() == null) {
                    showAlert("Peringatan", "Pilih pengaduan terlebih dahulu.");
                    return;
                }
                if (evidence.isEmpty()) {
                    showAlert("Peringatan", "Pilih setidaknya satu file bukti.");
                    return;
                }

                uploadButton.setDisable(true);
                uploadButton.setText("Mengunggah...");
                int complaintId = complaintBox.getValue()
                    .get("id").getAsInt();

                Task<String> uploadTask = new Task<>() {
                    @Override
                    protected String call() throws Exception {
                        Map<String, String> fields = new HashMap<>();
                        fields.put("complaint_id", String.valueOf(complaintId));
                        HttpResponse<String> response = ApiClient.postMultipart(
                            "complaints/upload_evidence.php", fields, evidence
                        );
                        JsonObject result = JsonParser.parseString(
                            response.body()
                        ).getAsJsonObject();
                        if (response.statusCode() < 200
                                || response.statusCode() >= 300
                                || !result.has("success")
                                || !result.get("success").getAsBoolean()) {
                            throw new Exception(result.has("message")
                                ? result.get("message").getAsString()
                                : "Upload bukti gagal.");
                        }
                        return result.get("message").getAsString();
                    }
                };

                uploadTask.setOnSucceeded(done -> {
                    showAlert("Upload Berhasil", uploadTask.getValue());
                    showEvidenceUpload();
                });
                uploadTask.setOnFailed(failed -> {
                    uploadButton.setDisable(false);
                    uploadButton.setText("Unggah Bukti");
                    Throwable error = uploadTask.getException();
                    showAlert(
                        "Upload Gagal",
                        error == null ? "Tidak dapat mengunggah bukti."
                            : error.getMessage()
                    );
                });

                Thread uploadThread = new Thread(uploadTask);
                uploadThread.setDaemon(true);
                uploadThread.start();
            });

            VBox form = createFormContainer();
            form.getChildren().addAll(
                formLabel("Pengaduan"),
                complaintBox,
                formLabel("Bukti Pendukung"),
                chooseButton,
                evidenceLabel,
                uploadButton
            );
            content.getChildren().add(form);
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat pengaduan: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void chooseEvidenceFiles(
        List<Path> selectedEvidence,
        Label evidenceLabel
    ) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Bukti Pengaduan");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Bukti (JPG, PNG, PDF)",
                "*.jpg", "*.jpeg", "*.png", "*.pdf"
            )
        );
        List<File> files = chooser.showOpenMultipleDialog(stage);
        if (files == null || files.isEmpty()) {
            return;
        }

        List<Path> combined = new ArrayList<>(selectedEvidence);
        try {
            for (File file : files) {
                Path path = file.toPath();
                if (combined.contains(path)) {
                    continue;
                }
                String filename = file.getName().toLowerCase();
                if (!(filename.endsWith(".jpg")
                        || filename.endsWith(".jpeg")
                        || filename.endsWith(".png")
                        || filename.endsWith(".pdf"))) {
                    showAlert(
                        "Format Tidak Didukung",
                        "File bukti harus JPG, PNG, atau PDF."
                    );
                    return;
                }
                if (Files.size(path) > 5L * 1024 * 1024) {
                    showAlert(
                        "Ukuran File Terlalu Besar",
                        "Setiap file bukti maksimal 5 MB."
                    );
                    return;
                }
                combined.add(path);
            }
        } catch (Exception ex) {
            showAlert(
                "Gagal Membaca File",
                ex.getMessage() == null
                    ? "File bukti tidak dapat dibaca."
                    : ex.getMessage()
            );
            return;
        }

        if (combined.size() > 5) {
            showAlert("Peringatan", "Maksimal 5 file bukti.");
            return;
        }

        selectedEvidence.clear();
        selectedEvidence.addAll(combined);
        evidenceLabel.setText(
            selectedEvidence.size() + " file: "
                + selectedEvidence.stream()
                    .map(path -> path.getFileName().toString())
                    .reduce((first, next) -> first + ", " + next)
                    .orElse("")
        );
    }

    // ================= TRACKING STATUS =================

    private void showTracking() {

        setContent(
            "Tracking Status",
            "Pantau perkembangan dan riwayat pengaduan Anda."
        );

        Label loading =
            new Label("Memuat daftar pengaduan...");

        content.getChildren().add(loading);

        Task<List<JsonObject>> task = new Task<>() {

            @Override
            protected List<JsonObject> call() throws Exception {
                return fetchAllComplaints();
            }
        };

        task.setOnSucceeded(event -> {

            List<JsonObject> complaints = task.getValue();

            content.getChildren().remove(loading);

            if (complaints.isEmpty()) {
                content.getChildren().add(
                    new Label("Belum ada pengaduan untuk dilacak.")
                );
                return;
            }

            ComboBox<JsonObject> complaintBox = new ComboBox<>();
            complaintBox.getItems().addAll(complaints);
            complaintBox.setMaxWidth(650);
            complaintBox.setPromptText("Pilih pengaduan");

            complaintBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(JsonObject complaint) {
                    return complaint == null ? ""
                        : getJsonValue(complaint, "title");
                }

                @Override
                public JsonObject fromString(String value) {
                    return null;
                }
            });

            VBox trackingContent = new VBox(15);

            Button viewButton =
                actionButton("Lihat Tracking", TEAL);

            viewButton.setOnAction(e -> {

                JsonObject selected = complaintBox.getValue();

                if (selected == null) {
                    showAlert(
                        "Peringatan",
                        "Silakan pilih pengaduan terlebih dahulu."
                    );
                    return;
                }

                loadTrackingHistory(
                    selected, trackingContent, viewButton
                );
            });

            content.getChildren().addAll(
                formLabel("Pilih Pengaduan"),
                complaintBox,
                viewButton,
                trackingContent
            );
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat pengaduan: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadTrackingHistory(
        JsonObject complaint,
        VBox trackingContent,
        Button viewButton
    ) {

        trackingContent.getChildren().clear();

        Label loading =
            new Label("Mengambil riwayat pengaduan...");

        trackingContent.getChildren().add(loading);

        viewButton.setDisable(true);

        int complaintId = complaint.get("id").getAsInt();

        Task<JsonArray> task = new Task<>() {

            @Override
            protected JsonArray call() throws Exception {

                HttpResponse<String> response =
                    ApiClient.get(
                        "complaints/history.php?complaint_id="
                        + complaintId
                    );

                JsonObject result =
                    JsonParser.parseString(response.body()).getAsJsonObject();

                if (response.statusCode() != 200
                        || !result.get("success").getAsBoolean()) {

                    throw new Exception(
                        result.has("message")
                        ? result.get("message").getAsString()
                        : "Gagal mengambil riwayat."
                    );
                }

                return result.getAsJsonArray("data");
            }
        };

        task.setOnSucceeded(event -> {

            viewButton.setDisable(false);
            trackingContent.getChildren().clear();

            JsonArray history = task.getValue();

            VBox card = createFormContainer();

            Label title = new Label(
                getJsonValue(complaint, "title")
            );

            title.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
            );

            title.setTextFill(Color.web(NAVY));

            card.getChildren().addAll(
                title,
                new Label(
                    "Kategori: "
                    + getJsonValue(complaint, "category_name")
                ),
                new Label(
                    "Lokasi: "
                    + getJsonValue(complaint, "location")
                ),
                new Label(
                    "Status saat ini: "
                    + getJsonValue(complaint, "status")
                )
            );

            trackingContent.getChildren().addAll(
                sectionTitle("Informasi Pengaduan"),
                card,
                sectionTitle("Riwayat Perubahan Status")
            );

            if (history.size() == 0) {
                trackingContent.getChildren().add(
                    new Label("Belum ada riwayat perubahan status.")
                );
                return;
            }

            for (int i = 0; i < history.size(); i++) {

                JsonObject item =
                    history.get(i).getAsJsonObject();

                VBox historyCard = createFormContainer();

                Label step = new Label("Riwayat ke-" + (i + 1));
                step.setFont(
                    Font.font("Arial", FontWeight.BOLD, 15)
                );

                Label change = new Label(
                    getJsonValue(item, "previous_status")
                    + "  →  "
                    + getJsonValue(item, "new_status")
                );

                change.setFont(
                    Font.font("Arial", FontWeight.BOLD, 14)
                );

                change.setTextFill(Color.web(TEAL));

                historyCard.getChildren().addAll(
                    step,
                    change,
                    new Label(
                        "Waktu: "
                        + getJsonValue(item, "changed_at")
                    ),
                    new Label(
                        "Diubah oleh: "
                        + getJsonValue(item, "changed_by_name")
                        + " ("
                        + getJsonValue(item, "changed_by_role")
                        + ")"
                    )
                );

                trackingContent.getChildren().add(historyCard);
            }
        });

        task.setOnFailed(event -> {

            viewButton.setDisable(false);
            trackingContent.getChildren().clear();

            trackingContent.getChildren().add(
                new Label(
                    "Gagal mengambil riwayat: "
                    + task.getException().getMessage()
                )
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= KONFIRMASI PENYELESAIAN =================

    private void showConfirmation() {

        setContent(
            "Konfirmasi Penyelesaian",
            "Periksa hasil penanganan pengaduan dan berikan konfirmasi."
        );

        Label loading = new Label("Memuat pengaduan...");
        content.getChildren().add(loading);

        Task<List<JsonObject>> task = new Task<>() {

            @Override
            protected List<JsonObject> call() throws Exception {

                List<JsonObject> all = fetchAllComplaints();
                List<JsonObject> pending = new ArrayList<>();

                for (JsonObject complaint : all) {

                    if ("MENUNGGU_KONFIRMASI".equals(
                            getJsonValue(complaint, "status"))) {

                        pending.add(complaint);
                    }
                }

                return pending;
            }
        };

        task.setOnSucceeded(event -> {

            content.getChildren().remove(loading);

            List<JsonObject> complaints = task.getValue();

            if (complaints.isEmpty()) {
                content.getChildren().add(
                    new Label(
                        "Tidak ada pengaduan yang menunggu konfirmasi."
                    )
                );
                return;
            }

            ComboBox<JsonObject> complaintBox = new ComboBox<>();
            complaintBox.getItems().addAll(complaints);
            complaintBox.setMaxWidth(650);
            complaintBox.setPromptText("Pilih pengaduan");

            complaintBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(JsonObject complaint) {
                    return complaint == null ? ""
                        : getJsonValue(complaint, "title");
                }

                @Override
                public JsonObject fromString(String value) {
                    return null;
                }
            });

            VBox detailContainer = new VBox(15);

            Button detailButton =
                actionButton("Lihat Detail Pengaduan", NAVY);

            detailButton.setOnAction(e -> {

                JsonObject selected = complaintBox.getValue();

                if (selected == null) {
                    showAlert(
                        "Peringatan",
                        "Pilih pengaduan terlebih dahulu."
                    );
                    return;
                }

                loadConfirmationDetail(
                    selected, detailContainer, detailButton
                );
            });

            content.getChildren().addAll(
                formLabel("Pilih Pengaduan"),
                complaintBox,
                detailButton,
                detailContainer
            );
        });

        task.setOnFailed(event ->
            loading.setText(
                "Gagal memuat pengaduan: "
                + task.getException().getMessage()
            )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= DETAIL KONFIRMASI =================

    private void loadConfirmationDetail(
        JsonObject complaint,
        VBox detailContainer,
        Button detailButton
    ) {

        detailContainer.getChildren().clear();

        Label loading =
            new Label("Memuat detail pengaduan...");

        detailContainer.getChildren().add(loading);
        detailButton.setDisable(true);

        int complaintId = complaint.get("id").getAsInt();

        Task<JsonObject> task = new Task<>() {

            @Override
            protected JsonObject call() throws Exception {

                HttpResponse<String> response =
                    ApiClient.get(
                        "complaints/detail.php?id=" + complaintId
                    );

                return getApiData(
                    response.body(), response.statusCode()
                );
            }
        };

        task.setOnSucceeded(event -> {

            detailButton.setDisable(false);
            detailContainer.getChildren().clear();

            JsonObject data = task.getValue();
            JsonObject detail = data.getAsJsonObject("complaint");

            VBox card = createFormContainer();

            Label title = new Label(
                getJsonValue(detail, "title")
            );

            title.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
            );

            title.setTextFill(Color.web(NAVY));

            Label description = new Label(
                "Deskripsi:\n"
                + getJsonValue(detail, "description")
            );

            description.setWrapText(true);

            card.getChildren().addAll(
                title,
                new Label(
                    "Kategori: "
                    + getJsonValue(detail, "category_name")
                ),
                new Label(
                    "Lokasi: "
                    + getJsonValue(detail, "location")
                ),
                description,
                new Label(
                    "Status: "
                    + getJsonValue(detail, "status")
                )
            );

            // Tanggapan ditampilkan sebagai data JSON
            // agar tidak mengasumsikan nama field yang belum diverifikasi.

            VBox responseBox = new VBox(10);

            JsonArray responses = data.getAsJsonArray("responses");

            if (responses != null && responses.size() > 0) {

                for (JsonElement element : responses) {

                    JsonObject response = element.getAsJsonObject();

                    VBox responseCard = createFormContainer();

                    Label responseText = new Label(
                        response.toString()
                    );

                    responseText.setWrapText(true);

                    responseCard.getChildren().add(responseText);
                    responseBox.getChildren().add(responseCard);
                }

            } else {

                responseBox.getChildren().add(
                    new Label("Belum ada tanggapan petugas.")
                );
            }

            VBox confirmationForm = createFormContainer();

            Label instruction = new Label(
                "Apakah Anda puas dengan hasil penyelesaian pengaduan ini?"
            );

            instruction.setWrapText(true);

            TextArea noteField = new TextArea();

            noteField.setPromptText(
                "Tuliskan alasan jika Anda belum puas dengan penyelesaian..."
            );

            noteField.setPrefRowCount(4);
            noteField.setWrapText(true);

            Label noteInfo = new Label(
                "Alasan wajib diisi jika menolak (5–1000 karakter)."
            );

            noteInfo.setWrapText(true);
            noteInfo.setTextFill(Color.web("#778494"));

            Button acceptButton =
                actionButton("Terima Penyelesaian", TEAL);

            Button rejectButton =
                actionButton("Tolak Penyelesaian", "#C65B5B");

            acceptButton.setOnAction(e -> {

                Alert confirmation =
                    new Alert(Alert.AlertType.CONFIRMATION);

                confirmation.setTitle("Konfirmasi Penyelesaian");
                confirmation.setHeaderText(null);

                confirmation.setContentText(
                    "Apakah Anda yakin ingin menerima penyelesaian ini?"
                );

                confirmation.showAndWait().ifPresent(answer -> {

                    if (answer == ButtonType.OK) {
                        sendConfirmation(
                            complaintId, "accept", "",
                            acceptButton, rejectButton
                        );
                    }
                });
            });

            rejectButton.setOnAction(e -> {

                String note = noteField.getText().trim();

                if (note.length() < 5 || note.length() > 1000) {
                    showAlert(
                        "Peringatan",
                        "Alasan penolakan harus 5 sampai 1000 karakter."
                    );
                    return;
                }

                Alert confirmation =
                    new Alert(Alert.AlertType.CONFIRMATION);

                confirmation.setTitle("Tolak Penyelesaian");
                confirmation.setHeaderText(null);

                confirmation.setContentText(
                    "Apakah Anda yakin ingin menolak penyelesaian ini?"
                );

                confirmation.showAndWait().ifPresent(answer -> {

                    if (answer == ButtonType.OK) {
                        sendConfirmation(
                            complaintId, "reject", note,
                            acceptButton, rejectButton
                        );
                    }
                });
            });

            confirmationForm.getChildren().addAll(
                sectionTitle("Konfirmasi Hasil Penanganan"),
                instruction,
                acceptButton,
                rejectButton,
                noteField,
                noteInfo
            );

            detailContainer.getChildren().addAll(
                sectionTitle("Detail Pengaduan"),
                card,
                sectionTitle("Tanggapan Petugas"),
                responseBox,
                confirmationForm
            );
        });

        task.setOnFailed(event -> {

            detailButton.setDisable(false);
            detailContainer.getChildren().clear();

            detailContainer.getChildren().add(
                new Label(
                    "Gagal memuat detail: "
                    + task.getException().getMessage()
                )
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= KIRIM KONFIRMASI =================

    private void sendConfirmation(
        int complaintId,
        String decision,
        String note,
        Button acceptButton,
        Button rejectButton
    ) {

        acceptButton.setDisable(true);
        rejectButton.setDisable(true);

        Task<String> task = new Task<>() {

            @Override
            protected String call() throws Exception {

                Map<String, String> fields = new HashMap<>();

                fields.put(
                    "complaint_id",
                    String.valueOf(complaintId)
                );

                fields.put("decision", decision);

                if ("reject".equals(decision)) {
                    fields.put("note", note);
                }

                HttpResponse<String> response =
                    ApiClient.postMultipart(
                        "complaints/confirm.php", fields
                    );

                JsonObject result =
                    JsonParser.parseString(response.body()).getAsJsonObject();

                if (response.statusCode() < 200
                        || response.statusCode() >= 300
                        || !result.get("success").getAsBoolean()) {

                    throw new Exception(
                        result.has("message")
                        ? result.get("message").getAsString()
                        : "Konfirmasi gagal dikirim."
                    );
                }

                return result.get("message").getAsString();
            }
        };

        task.setOnSucceeded(event -> {

            acceptButton.setDisable(false);
            rejectButton.setDisable(false);

            showAlert(
                "Konfirmasi Berhasil",
                task.getValue()
            );

            showConfirmation();
        });

        task.setOnFailed(event -> {

            acceptButton.setDisable(false);
            rejectButton.setDisable(false);

            showAlert(
                "Konfirmasi Gagal",
                task.getException().getMessage()
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= UI HELPERS =================

    private VBox createFormContainer() {

        VBox form = new VBox(12);
        form.setPadding(new Insets(25));
        form.setMaxWidth(Double.MAX_VALUE);
        form.setMinWidth(0);
        VBox.setVgrow(form, Priority.NEVER);

        form.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 10;"
        );

        return form;
    }

    private Label formLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setTextFill(Color.web(TEXT));

        return label;
    }

    private Label sectionTitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        label.setTextFill(Color.web(NAVY));

        return label;
    }

    private Button actionButton(String text, String color) {

        Button button = new Button(text);
        button.setPrefHeight(42);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        button.setStyle(
            "-fx-background-color: " + color + ";"
            + "-fx-background-radius: 7;"
            + "-fx-cursor: hand;"
            + "-fx-padding: 10 18 10 18;"
        );

        return button;
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ================= LOGOUT =================

    private void logout() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin keluar?");

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                ApiClient.clearSession();
                onLogout.run();
            }
        });
    }
}
