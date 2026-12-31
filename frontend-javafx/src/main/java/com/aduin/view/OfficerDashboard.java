
package com.aduin.view;

import com.aduin.service.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.http.HttpResponse;
import java.time.LocalDate;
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

public class OfficerDashboard {

    private final String NAVY = "#173B63";
    private final String TEAL = "#2A9D8F";
    private final String BACKGROUND = "#EAF1F7";
    private final String TEXT = "#263445";

    private final String officerId;
    private final Runnable onLogout;

    private final ObservableList<JsonObject> complaints =
            FXCollections.observableArrayList();

    private TableView<JsonObject> table;
    private Label infoLabel;
    private Stage stage;
    private BorderPane root;
    private VBox contentArea;

    public OfficerDashboard(String officerId) {
        this(officerId, () -> {});
    }

    public OfficerDashboard(String officerId, Runnable onLogout) {
        this.officerId = officerId;
        this.onLogout = onLogout;
    }

    public void show(Stage primaryStage) {
        stage = primaryStage;

        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        root.setLeft(createSidebar());
        root.setTop(createHeader());

        contentArea = new VBox();
        root.setCenter(contentArea);

        Scene scene = new Scene(root, 1200, 780);

        stage.setTitle("ADUIN - Dashboard Officer");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.show();

        loadComplaints();
        showDashboard();
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox sidebar = new VBox(11);
        sidebar.setPadding(new Insets(24, 16, 12, 16));
        sidebar.setMinHeight(0);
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

        Separator separator = new Separator();
        separator.setStyle("-fx-opacity: 0.55;");

        Button dashboardButton = menuButton("▦", "Dashboard");
        dashboardButton.setOnAction(e -> showDashboard());

        Button complaintButton = menuButton("▱", "Daftar Pengaduan");
        complaintButton.setOnAction(e -> showComplaintList());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutButton = menuButton("↪", "Logout");
        logoutButton.setOnAction(e -> {
            ApiClient.clearSession();
            onLogout.run();
        });

        sidebar.getChildren().addAll(
                brand, separator, dashboardButton, complaintButton, spacer, logoutButton
        );
        return sidebar;
    }

    private Button menuButton(String icon, String text) {
        Label iconLabel = new Label(icon);
        iconLabel.setMinWidth(22);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setFont(Font.font("Segoe UI Symbol", FontWeight.NORMAL, 17));
        iconLabel.setTextFill(Color.WHITE);

        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("Arial", 14));
        textLabel.setTextFill(Color.WHITE);

        HBox graphic = new HBox(13, iconLabel, textLabel);
        graphic.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(graphic);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPrefHeight(48);
        button.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background-radius: 10;"
                + "-fx-cursor: hand;"
                + "-fx-padding: 10 13;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.16);"
                + "-fx-background-radius: 10;"
                + "-fx-cursor: hand;"
                + "-fx-padding: 10 13;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background-radius: 10;"
                + "-fx-cursor: hand;"
                + "-fx-padding: 10 13;"
        ));

        return button;
    }
    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_RIGHT);
        header.setPadding(new Insets(14, 30, 14, 30));
        header.setSpacing(10);
        header.setStyle(
                "-fx-background-color: white;"
                + "-fx-border-color: transparent transparent #E4E9ED transparent;"
        );

        Label userIcon = new Label("♙");
        userIcon.setFont(Font.font("Arial", 20));
        userIcon.setTextFill(Color.web("#526678"));

        Label role = new Label("Petugas  |  Officer");
        role.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        role.setTextFill(Color.web(NAVY));

        Label dropdown = new Label("⌄");
        dropdown.setFont(Font.font("Arial", 17));
        dropdown.setTextFill(Color.web("#71808D"));

        header.getChildren().addAll(userIcon, role, dropdown);
        return header;
    }

    // ================= CONTENT HELPER =================

    private void setContent(String title, String subtitle) {

        contentArea = new VBox(18);
        contentArea.setPadding(new Insets(32, 34, 36, 34));
        contentArea.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#F5F8FA, #EDF3F7);"
        );

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        heading.setTextFill(Color.web("#142C43"));

        Label description = new Label(subtitle);
        description.setFont(Font.font("Arial", 16));
        description.setTextFill(Color.web("#657583"));

        contentArea.getChildren().addAll(heading, description);

        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: " + BACKGROUND + ";"
        );

        root.setCenter(scroll);
    }

    // ================= DASHBOARD =================

    private void showDashboard() {

        setContent(
                "Dashboard Officer",
                "Kelola pengaduan dan pantau proses tindak lanjut."
        );

        int total = complaints.size();
        int processing = 0;
        int completed = 0;
        int rejected = 0;

        for (JsonObject complaint : complaints) {

            String status = getValue(complaint, "status");

            switch (status) {
                case "SEDANG_DIPROSES" -> processing++;
                case "SELESAI" -> completed++;
                case "DITOLAK" -> rejected++;
                default -> {
                }
            }
        }

        HBox statistics = new HBox(15);
        statistics.setAlignment(Pos.CENTER_LEFT);

        statistics.getChildren().addAll(
                createStatCard(
                        "Total Pengaduan",
                        String.valueOf(total),
                        NAVY
                ),
                createStatCard(
                        "Sedang Diproses",
                        String.valueOf(processing),
                        "#D69B36"
                ),
                createStatCard(
                        "Selesai",
                        String.valueOf(completed),
                        TEAL
                ),
                createStatCard(
                        "Ditolak",
                        String.valueOf(rejected),
                        "#C65B5B"
                )
        );

        Label recentTitle = new Label("Pengaduan Terbaru");
        recentTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );
        recentTitle.setTextFill(Color.web(NAVY));

        TableView<JsonObject> recentTable =
                createComplaintTable();

        // Tampilkan maksimal 10 pengaduan terbaru.
        int limit = Math.min(10, complaints.size());

        recentTable.setItems(
                FXCollections.observableArrayList(
                        complaints.subList(0, limit)
                )
        );

        // Tinggi tabel dibatasi agar area tabel yang dapat di-scroll,
        // bukan seluruh dashboard.
        recentTable.setPrefHeight(250);
        recentTable.setMinHeight(150);
        recentTable.setMaxHeight(250);

        Button listButton =
                actionButton("Lihat Semua Pengaduan", TEAL);

        listButton.setOnAction(e -> showComplaintList());

        Label emptyLabel = new Label(
                "Belum ada pengaduan yang tersedia."
        );

        // Header, deskripsi, dan empat kartu statistik tetap berada
        // di bagian atas dan tidak ikut di-scroll.
        Label heading = (Label) contentArea.getChildren().get(0);
        Label description = (Label) contentArea.getChildren().get(1);

        VBox fixedHeader = new VBox(14);
        fixedHeader.setPadding(new Insets(22, 34, 12, 34));
        fixedHeader.setStyle("-fx-background-color: " + BACKGROUND + ";");
        fixedHeader.getChildren().addAll(
                heading,
                description,
                statistics
        );

        // Hanya bagian Pengaduan Terbaru yang berada di area scroll.
        VBox recentSection = new VBox(12);
        recentSection.setMinHeight(0);
        recentSection.setPadding(new Insets(8, 34, 12, 34));
        recentSection.setStyle("-fx-background-color: " + BACKGROUND + ";");

        if (complaints.isEmpty()) {
            recentSection.getChildren().addAll(
                    recentTitle,
                    emptyLabel
            );
        } else {
            recentSection.getChildren().addAll(
                    recentTitle,
                    recentTable
            );
            VBox.setVgrow(recentTable, Priority.ALWAYS);
        }

        HBox dashboardActionBar = new HBox(listButton);
        dashboardActionBar.setAlignment(Pos.CENTER_LEFT);
        dashboardActionBar.setPadding(new Insets(8, 34, 8, 34));
        dashboardActionBar.setStyle(
                "-fx-background-color: #F5F8FA;"
                + "-fx-border-color: #DCE5EB transparent transparent transparent;"
        );

        BorderPane dashboardLayout = new BorderPane();
        dashboardLayout.setMinHeight(0);
        dashboardLayout.setTop(fixedHeader);
        dashboardLayout.setCenter(recentSection);
        dashboardLayout.setBottom(dashboardActionBar);
        dashboardLayout.setStyle("-fx-background-color: " + BACKGROUND + ";");

        root.setCenter(dashboardLayout);
    }

    private VBox createStatCard(
            String title,
            String value,
            String color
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

    // ================= DAFTAR PENGADUAN =================

    private void showComplaintList() {

        setContent(
                "Daftar Pengaduan",
                "Lihat dan kelola seluruh pengaduan yang menjadi tanggung jawab Anda."
        );

        infoLabel = new Label(
                "Total pengaduan yang ditampilkan: "
                + complaints.size()
        );
        infoLabel.setTextFill(Color.web(TEXT));

        table = createComplaintTable();

        Button refreshButton =
                actionButton("Muat Ulang", NAVY);
        refreshButton.setOnAction(e -> loadComplaints());

        Button detailButton =
                actionButton("Lihat Detail", TEAL);
        detailButton.setOnAction(e -> showDetail());

        Button verifyButton =
                actionButton("Verifikasi", NAVY);
        verifyButton.setOnAction(e -> verifyComplaint());

        Button assignButton =
                actionButton("Tugaskan", TEAL);
        assignButton.setOnAction(e -> assignComplaint());

        Button followUpButton =
                actionButton("Tindak Lanjut", NAVY);
        followUpButton.setOnAction(e -> addFollowUp());

        Button confirmButton =
                actionButton("Minta Konfirmasi", TEAL);
        confirmButton.setOnAction(e -> requestConfirmation());

        Button responseButton =
                actionButton("Kirim Tanggapan", NAVY);
        responseButton.setOnAction(e -> sendResponse());

        HBox actions = new HBox(
                10,
                refreshButton,
                detailButton,
                verifyButton,
                assignButton,
                followUpButton,
                confirmButton,
                responseButton
        );

        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(5, 0, 0, 0));

        ScrollPane actionScroll = new ScrollPane(actions);
        actionScroll.setFitToHeight(true);
        actionScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );
        actionScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );
        actionScroll.setStyle(
                "-fx-background-color: transparent;"
        );

        // Judul dan jumlah pengaduan tetap berada di atas.
        // TableView mengelola scroll barisnya sendiri sehingga header kolom
        // (ID, Judul, Kategori, Status, Tanggal) tidak ikut menghilang.
        VBox listHeader = new VBox(12);
        listHeader.setPadding(new Insets(32, 34, 14, 34));
        listHeader.setStyle("-fx-background-color: " + BACKGROUND + ";");
        listHeader.getChildren().addAll(
                (Label) contentArea.getChildren().get(0),
                (Label) contentArea.getChildren().get(1),
                infoLabel
        );

        // Beri jarak kiri dan kanan pada tabel agar sejajar dengan
        // konten dashboard dan tidak menempel pada sidebar/jendela.
        VBox tableContainer = new VBox(table);
        tableContainer.setPadding(new Insets(0, 34, 0, 34));
        tableContainer.setFillWidth(true);
        tableContainer.setMinHeight(0);
        tableContainer.setStyle("-fx-background-color: " + BACKGROUND + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane listLayout = new BorderPane();
        listLayout.setTop(listHeader);
        listLayout.setCenter(tableContainer);
        listLayout.setBottom(actionScroll);
        listLayout.setStyle("-fx-background-color: " + BACKGROUND + ";");

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        actionScroll.setFitToHeight(true);
        actionScroll.setPadding(new Insets(10, 34, 12, 34));
        actionScroll.setStyle(
                "-fx-background-color: #F5F8FA;"
                + "-fx-border-color: #DCE5EB transparent transparent transparent;"
        );

        root.setCenter(listLayout);
    }

    // ================= TABLE =================

    private TableView<JsonObject> createComplaintTable() {

        TableView<JsonObject> complaintTable =
                new TableView<>();

        complaintTable.setItems(complaints);

        complaintTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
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

        complaintTable.getColumns().add(idColumn);
        complaintTable.getColumns().add(titleColumn);
        complaintTable.getColumns().add(categoryColumn);
        complaintTable.getColumns().add(statusColumn);
        complaintTable.getColumns().add(dateColumn);

        return complaintTable;
    }

    // ================= LOAD COMPLAINTS =================

    private void loadComplaints() {

        try {

            HttpResponse<String> response = ApiClient.get(
                    "complaints/list.php?page=1&per_page=50"
            );

            JsonObject result = JsonParser.parseString(
                    response.body()
            ).getAsJsonObject();

            if (!isSuccess(result)) {

                if (infoLabel != null) {
                    infoLabel.setText(
                            "Gagal mengambil data: "
                            + getMessage(result)
                    );
                }

                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal Memuat Data",
                        getMessage(result)
                );

                return;
            }

            JsonObject data = result.getAsJsonObject("data");
            JsonArray items = extractComplaintArray(data);

            if (items == null) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Kesalahan Data",
                        "Format daftar pengaduan belum dikenali."
                );
                return;
            }

            complaints.clear();

            for (JsonElement element : items) {
                if (element.isJsonObject()) {
                    complaints.add(element.getAsJsonObject());
                }
            }

            if (infoLabel != null) {
                infoLabel.setText(
                        "Total pengaduan yang ditampilkan: "
                        + complaints.size()
                );
            }

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Koneksi",
                    ex.getMessage()
            );
        }
    }

    private JsonArray extractComplaintArray(JsonObject data) {

        if (data == null) {
            return null;
        }

        String[] possibleKeys = {
            "items", "complaints", "results", "data"
        };

        for (String key : possibleKeys) {

            if (data.has(key)
                    && data.get(key).isJsonArray()) {
                return data.getAsJsonArray(key);
            }
        }

        return null;
    }

    // ================= DETAIL =================

    private void showDetail() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        try {

            HttpResponse<String> response = ApiClient.get(
                    "complaints/detail.php?id="
                    + getValue(selected, "id")
            );

            JsonObject result = JsonParser.parseString(
                    response.body()
            ).getAsJsonObject();

            if (!isSuccess(result)) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal",
                        getMessage(result)
                );
                return;
            }

            JsonObject data = result.getAsJsonObject("data");
            JsonObject complaint =
                    data.getAsJsonObject("complaint");

            StringBuilder detail = new StringBuilder();

            detail.append("ID: ")
                    .append(getValue(complaint, "id"))
                    .append("\n\nJudul: ")
                    .append(getValue(complaint, "title"))
                    .append("\n\nDeskripsi: ")
                    .append(getValue(complaint, "description"))
                    .append("\n\nLokasi: ")
                    .append(getValue(complaint, "location"))
                    .append("\n\nStatus: ")
                    .append(getValue(complaint, "status"))
                    .append("\n\nBukti: ")
                    .append(getArrayCount(data, "evidences"))
                    .append(" file\nTanggapan: ")
                    .append(getArrayCount(data, "responses"))
                    .append("\nTindak lanjut: ")
                    .append(getArrayCount(data, "follow_ups"))
                    .append("\nRiwayat status: ")
                    .append(getArrayCount(data, "history"))
                    .append(" catatan");

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Detail Pengaduan",
                    detail.toString()
            );

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan",
                    ex.getMessage()
            );
        }
    }

    // ================= VERIFIKASI =================

    private void verifyComplaint() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        if (!"MENUNGGU_VERIFIKASI".equals(
                getValue(selected, "status"))) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Tidak Bisa Diverifikasi",
                    "Pengaduan ini tidak sedang menunggu verifikasi."
            );
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                "approve",
                "approve",
                "reject"
        );

        dialog.setTitle("Verifikasi Pengaduan");
        dialog.setHeaderText("Pilih tindakan verifikasi");
        dialog.setContentText("Tindakan:");

        dialog.showAndWait().ifPresent(action -> {

            Map<String, String> fields = new HashMap<>();

            fields.put(
                    "complaint_id",
                    getValue(selected, "id")
            );
            fields.put("action", action);

            if ("reject".equals(action)) {

                TextInputDialog noteDialog =
                        new TextInputDialog();

                noteDialog.setTitle("Alasan Penolakan");
                noteDialog.setHeaderText(
                        "Masukkan alasan penolakan"
                );
                noteDialog.setContentText("Catatan:");

                var answer = noteDialog.showAndWait();

                if (answer.isEmpty()
                        || answer.get().trim().length() < 5) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Peringatan",
                            "Alasan penolakan minimal 5 karakter."
                    );
                    return;
                }

                fields.put("note", answer.get().trim());
            }

            sendForm(
                    "complaints/verify.php",
                    fields,
                    "Verifikasi Pengaduan"
            );
        });
    }

    // ================= PENUGASAN =================

    private void assignComplaint() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        String status = getValue(selected, "status");

        if (!"DIVERIFIKASI".equals(status)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Tidak Bisa Ditugaskan",
                    "Penugasan hanya dapat dilakukan pada "
                    + "pengaduan berstatus DIVERIFIKASI."
            );
            return;
        }

        TextInputDialog descriptionDialog =
                new TextInputDialog();

        descriptionDialog.setTitle("Penugasan Pengaduan");
        descriptionDialog.setHeaderText(
                "Masukkan deskripsi penugasan"
        );
        descriptionDialog.setContentText("Deskripsi:");

        var descriptionAnswer =
                descriptionDialog.showAndWait();

        if (descriptionAnswer.isEmpty()) {
            return;
        }

        DatePicker deadlinePicker =
                new DatePicker(LocalDate.now().plusDays(7));

        Dialog<LocalDate> deadlineDialog =
                new Dialog<>();

        deadlineDialog.setTitle("Deadline Penugasan");
        deadlineDialog.setHeaderText(
                "Pilih tanggal deadline penanganan"
        );

        ButtonType saveButton = new ButtonType(
                "Simpan",
                ButtonBar.ButtonData.OK_DONE
        );

        deadlineDialog.getDialogPane()
                .getButtonTypes()
                .addAll(saveButton, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.getChildren().addAll(
                new Label("Tanggal deadline:"),
                deadlinePicker
        );

        deadlineDialog.getDialogPane().setContent(box);

        deadlineDialog.setResultConverter(button -> {
            if (button == saveButton) {
                return deadlinePicker.getValue();
            }
            return null;
        });

        var deadlineAnswer = deadlineDialog.showAndWait();

        if (deadlineAnswer.isEmpty()
                || deadlineAnswer.get() == null) {
            return;
        }

        if (!deadlineAnswer.get().isAfter(LocalDate.now())) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Deadline Tidak Valid",
                    "Deadline harus menggunakan tanggal mendatang."
            );
            return;
        }

        Map<String, String> fields = new HashMap<>();

        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("officer_id", officerId);
        fields.put(
                "description",
                descriptionAnswer.get().trim()
        );
        fields.put(
                "deadline",
                deadlineAnswer.get().toString() + " 23:59"
        );

        sendForm(
                "complaints/assign.php",
                fields,
                "Penugasan Pengaduan"
        );
    }

    // ================= TINDAK LANJUT =================

    private void addFollowUp() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        String status = getValue(selected, "status");

        if (!"MENUNGGU_TINDAK_LANJUT".equals(status)
                && !"SEDANG_DIPROSES".equals(status)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Tidak Bisa",
                    "Tindak lanjut hanya dapat dicatat pada "
                    + "status MENUNGGU_TINDAK_LANJUT atau "
                    + "SEDANG_DIPROSES."
            );
            return;
        }

        TextInputDialog descriptionDialog =
                new TextInputDialog();

        descriptionDialog.setTitle("Tindak Lanjut");
        descriptionDialog.setHeaderText(
                "Masukkan deskripsi tindak lanjut"
        );
        descriptionDialog.setContentText("Deskripsi:");

        var descriptionAnswer =
                descriptionDialog.showAndWait();

        if (descriptionAnswer.isEmpty()
                || descriptionAnswer.get().trim().length() < 5) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Peringatan",
                    "Deskripsi minimal 5 karakter."
            );
            return;
        }

        DatePicker deadlinePicker =
                new DatePicker(LocalDate.now().plusDays(7));

        Dialog<LocalDate> deadlineDialog =
                new Dialog<>();

        deadlineDialog.setTitle("Deadline Tindak Lanjut");
        deadlineDialog.setHeaderText(
                "Pilih tanggal deadline"
        );

        ButtonType saveButton = new ButtonType(
                "Simpan",
                ButtonBar.ButtonData.OK_DONE
        );

        deadlineDialog.getDialogPane()
                .getButtonTypes()
                .addAll(saveButton, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.getChildren().addAll(
                new Label("Tanggal deadline:"),
                deadlinePicker
        );

        deadlineDialog.getDialogPane().setContent(box);

        deadlineDialog.setResultConverter(button -> {
            if (button == saveButton) {
                return deadlinePicker.getValue();
            }
            return null;
        });

        var deadlineAnswer = deadlineDialog.showAndWait();

        if (deadlineAnswer.isEmpty()
                || deadlineAnswer.get() == null) {
            return;
        }

        Map<String, String> fields = new HashMap<>();

        fields.put("complaint_id", getValue(selected, "id"));
        fields.put(
                "description",
                descriptionAnswer.get().trim()
        );
        fields.put(
                "deadline",
                deadlineAnswer.get().toString() + " 23:59"
        );

        sendForm(
                "complaints/followup.php",
                fields,
                "Tindak Lanjut"
        );
    }

    // ================= MINTA KONFIRMASI =================

    private void requestConfirmation() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        String status = getValue(selected, "status");

        if (!"SEDANG_DIPROSES".equals(status)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Tidak Bisa Meminta Konfirmasi",
                    "Minta konfirmasi hanya dapat dilakukan pada "
                    + "pengaduan berstatus SEDANG_DIPROSES."
            );
            return;
        }

        TextInputDialog noteDialog = new TextInputDialog();

        noteDialog.setTitle("Minta Konfirmasi Penyelesaian");
        noteDialog.setHeaderText(
                "Masukkan catatan hasil penanganan untuk pelapor"
        );
        noteDialog.setContentText("Catatan penanganan:");

        var answer = noteDialog.showAndWait();

        if (answer.isEmpty()) {
            return;
        }

        String note = answer.get().trim();

        if (note.length() < 5) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Catatan Tidak Valid",
                    "Catatan hasil penanganan minimal 5 karakter."
            );
            return;
        }

        Map<String, String> fields = new HashMap<>();

        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("new_status", "MENUNGGU_KONFIRMASI");
        fields.put("note", note);

        sendForm(
                "complaints/update_status.php",
                fields,
                "Permintaan Konfirmasi"
        );
    }

    // ================= TANGGAPAN =================

    private void sendResponse() {

        JsonObject selected = getSelectedComplaint();

        if (selected == null) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Kirim Tanggapan");
        dialog.setHeaderText(
                "Masukkan tanggapan kepada pelapor"
        );
        dialog.setContentText("Tanggapan:");

        var answer = dialog.showAndWait();

        if (answer.isEmpty()
                || answer.get().trim().length() < 5) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Peringatan",
                    "Tanggapan minimal 5 karakter."
            );
            return;
        }

        Map<String, String> fields = new HashMap<>();

        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("message", answer.get().trim());

        sendForm(
                "complaints/respond.php",
                fields,
                "Tanggapan"
        );
    }

    // ================= API FORM =================

    private void sendForm(
            String endpoint,
            Map<String, String> fields,
            String title
    ) {

        try {

            HttpResponse<String> response =
                    ApiClient.postMultipart(endpoint, fields);

            JsonObject result = JsonParser.parseString(
                    response.body()
            ).getAsJsonObject();

            if (isSuccess(result)) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        title,
                        getMessage(result)
                );

                loadComplaints();

                if (table != null) {
                    table.refresh();
                }

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        title + " Gagal",
                        getMessage(result)
                );
            }

        } catch (Exception ex) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan Koneksi",
                    ex.getMessage()
            );
        }
    }

    // ================= HELPERS =================

    private JsonObject getSelectedComplaint() {

        if (table == null) {
            return null;
        }

        JsonObject selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Peringatan",
                    "Pilih pengaduan terlebih dahulu."
            );
        }

        return selected;
    }

    private boolean isSuccess(JsonObject result) {

        return result.has("success")
                && result.get("success").getAsBoolean();
    }

    private String getMessage(JsonObject result) {

        return result.has("message")
                ? result.get("message").getAsString()
                : "Tidak ada pesan dari server.";
    }

    private String getValue(JsonObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {
            return "-";
        }

        return object.get(key).getAsString();
    }

    private int getArrayCount(JsonObject data, String key) {

        if (data == null
                || !data.has(key)
                || !data.get(key).isJsonArray()) {
            return 0;
        }

        return data.getAsJsonArray(key).size();
    }

    private Button actionButton(String text, String color) {

        Button button = new Button(text);

        button.setTextFill(Color.WHITE);
        button.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );
        button.setPadding(new Insets(10, 15, 10, 15));
        button.setMinHeight(42);

        // Warna tombol solid dan selang-seling sesuai tema ADUIN.
        // NAVY (#173B63) dan TEAL (#2A9D8F).
        button.setStyle(
                "-fx-background-color: " + color + ";"
                + "-fx-background-radius: 8;"
                + "-fx-border-radius: 8;"
                + "-fx-border-color: transparent;"
                + "-fx-border-width: 1;"
                + "-fx-cursor: hand;"
                + "-fx-effect: dropshadow(gaussian, rgba(23,59,99,0.12), "
                + "5, 0.10, 0, 1);"
        );

        return button;
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
