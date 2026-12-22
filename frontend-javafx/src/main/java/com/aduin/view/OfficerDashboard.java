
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

    public OfficerDashboard(String officerId) {
        this(officerId, () -> {});
    }

    public OfficerDashboard(String officerId, Runnable onLogout) {
        this.officerId = officerId;
        this.onLogout = onLogout;
    }

    public void show(Stage primaryStage) {
        stage = primaryStage;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        root.setLeft(createSidebar());
        root.setCenter(createMainContent());

        Scene scene = new Scene(root, 1100, 680);

        stage.setTitle("ADUIN - Dashboard Officer");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.show();

        loadComplaints();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(30, 20, 20, 20));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: " + NAVY + ";");

        Label logo = new Label("ADUIN");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        logo.setTextFill(Color.WHITE);

        Label subtitle = new Label("Aduan & Informasi");
        subtitle.setTextFill(Color.web("#DCE8F5"));

        Separator separator = new Separator();

        Button dashboardButton = menuButton("Dashboard");
        dashboardButton.setOnAction(e -> loadComplaints());

        Button complaintButton = menuButton("Daftar Pengaduan");
        complaintButton.setOnAction(e -> loadComplaints());

        Button logoutButton = menuButton("Logout");
        logoutButton.setOnAction(e -> {
            ApiClient.clearSession();
            onLogout.run();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                logo, subtitle, separator,
                dashboardButton, complaintButton,
                spacer, logoutButton);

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
                + "-fx-padding: 12;");
        return button;
    }

    private VBox createMainContent() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(30));

        Label title = new Label("Dashboard Officer");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Kelola pengaduan dan pantau proses tindak lanjut.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web(TEXT));

        infoLabel = new Label("Memuat data pengaduan...");
        infoLabel.setTextFill(Color.web(TEXT));

        table = new TableView<>();
        table.setItems(complaints);
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<JsonObject, String> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getValue(data.getValue(), "id")));

        TableColumn<JsonObject, String> titleColumn =
                new TableColumn<>("Judul Pengaduan");
        titleColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getValue(data.getValue(), "title")));

        TableColumn<JsonObject, String> categoryColumn =
                new TableColumn<>("Kategori");
        categoryColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getValue(data.getValue(), "category_name")));

        TableColumn<JsonObject, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getValue(data.getValue(), "status")));

        TableColumn<JsonObject, String> dateColumn =
                new TableColumn<>("Tanggal");
        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getValue(data.getValue(), "created_at")));

        table.getColumns().addAll(
                idColumn, titleColumn,
                categoryColumn, statusColumn, dateColumn);

        Button refreshButton = actionButton("Muat Ulang", NAVY);
        refreshButton.setOnAction(e -> loadComplaints());

        Button detailButton = actionButton("Lihat Detail", TEAL);
        detailButton.setOnAction(e -> showDetail());

        Button verifyButton = actionButton("Verifikasi", NAVY);
        verifyButton.setOnAction(e -> verifyComplaint());

        Button assignButton = actionButton("Tugaskan", TEAL);
        assignButton.setOnAction(e -> assignComplaint());

        Button followUpButton = actionButton("Tindak Lanjut", TEAL);
        followUpButton.setOnAction(e -> addFollowUp());

        Button confirmButton =
                actionButton("Minta Konfirmasi", NAVY);
        confirmButton.setOnAction(e -> requestConfirmation());

        Button responseButton =
                actionButton("Kirim Tanggapan", NAVY);
        responseButton.setOnAction(e -> sendResponse());

        HBox actions = new HBox(
                10, refreshButton, detailButton,
                verifyButton, assignButton,
                followUpButton, confirmButton, responseButton);

        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(5, 0, 0, 0));

        ScrollPane actionScroll = new ScrollPane(actions);
        actionScroll.setFitToHeight(true);
        actionScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED);
        actionScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);
        actionScroll.setStyle("-fx-background-color: transparent;");

        content.getChildren().addAll(
                title, subtitle, infoLabel, table, actionScroll);

        VBox.setVgrow(table, Priority.ALWAYS);

        return content;
    }

    private void loadComplaints() {
        infoLabel.setText("Memuat data pengaduan...");
        complaints.clear();

        try {
            HttpResponse<String> response = ApiClient.get(
                    "complaints/list.php?page=1&per_page=50");

            JsonObject result = JsonParser.parseString(
                    response.body()).getAsJsonObject();

            if (!isSuccess(result)) {
                infoLabel.setText(
                        "Gagal mengambil data: " + getMessage(result));
                return;
            }

            JsonObject data = result.getAsJsonObject("data");
            JsonArray items = extractComplaintArray(data);

            if (items == null) {
                infoLabel.setText(
                        "Format daftar pengaduan belum dikenali.");
                return;
            }

            for (JsonElement element : items) {
                if (element.isJsonObject()) {
                    complaints.add(element.getAsJsonObject());
                }
            }

            infoLabel.setText(
                    "Total pengaduan yang ditampilkan: "
                    + complaints.size());

        } catch (Exception ex) {
            infoLabel.setText("Koneksi gagal: " + ex.getMessage());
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
            if (data.has(key) && data.get(key).isJsonArray()) {
                return data.getAsJsonArray(key);
            }
        }

        return null;
    }

    private void showDetail() {
        JsonObject selected = getSelectedComplaint();
        if (selected == null) {
            return;
        }

        try {
            HttpResponse<String> response = ApiClient.get(
                    "complaints/detail.php?id="
                    + getValue(selected, "id"));

            JsonObject result = JsonParser.parseString(
                    response.body()).getAsJsonObject();

            if (!isSuccess(result)) {
                showAlert(Alert.AlertType.ERROR,
                        "Gagal", getMessage(result));
                return;
            }

            JsonObject data = result.getAsJsonObject("data");
            JsonObject complaint = data.getAsJsonObject("complaint");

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

            showAlert(Alert.AlertType.INFORMATION,
                    "Detail Pengaduan", detail.toString());

        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Kesalahan", ex.getMessage());
        }
    }

    private void verifyComplaint() {
        JsonObject selected = getSelectedComplaint();
        if (selected == null) {
            return;
        }

        if (!"MENUNGGU_VERIFIKASI".equals(
                getValue(selected, "status"))) {
            showAlert(Alert.AlertType.WARNING,
                    "Tidak Bisa Diverifikasi",
                    "Pengaduan ini tidak sedang menunggu verifikasi.");
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                "approve", "approve", "reject");

        dialog.setTitle("Verifikasi Pengaduan");
        dialog.setHeaderText("Pilih tindakan verifikasi");
        dialog.setContentText("Tindakan:");

        dialog.showAndWait().ifPresent(action -> {
            Map<String, String> fields = new HashMap<>();
            fields.put("complaint_id",
                    getValue(selected, "id"));
            fields.put("action", action);

            if ("reject".equals(action)) {
                TextInputDialog noteDialog =
                        new TextInputDialog();

                noteDialog.setTitle("Alasan Penolakan");
                noteDialog.setHeaderText(
                        "Masukkan alasan penolakan");
                noteDialog.setContentText("Catatan:");

                var answer = noteDialog.showAndWait();

                if (answer.isEmpty()
                        || answer.get().trim().length() < 5) {
                    showAlert(Alert.AlertType.WARNING,
                            "Peringatan",
                            "Alasan penolakan minimal 5 karakter.");
                    return;
                }

                fields.put("note", answer.get().trim());
            }

            sendForm("complaints/verify.php",
                    fields, "Verifikasi Pengaduan");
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
            showAlert(Alert.AlertType.WARNING,
                    "Tidak Bisa Ditugaskan",
                    "Penugasan hanya dapat dilakukan pada "
                    + "pengaduan berstatus DIVERIFIKASI.");
            return;
        }

        TextInputDialog descriptionDialog =
                new TextInputDialog();

        descriptionDialog.setTitle("Penugasan Pengaduan");
        descriptionDialog.setHeaderText(
                "Masukkan deskripsi penugasan");
        descriptionDialog.setContentText("Deskripsi:");

        var descriptionAnswer =
                descriptionDialog.showAndWait();

        if (descriptionAnswer.isEmpty()) {
            return;
        }

        DatePicker deadlinePicker =
                new DatePicker(LocalDate.now().plusDays(7));

        Dialog<LocalDate> deadlineDialog = new Dialog<>();
        deadlineDialog.setTitle("Deadline Penugasan");
        deadlineDialog.setHeaderText(
                "Pilih tanggal deadline penanganan");

        ButtonType saveButton = new ButtonType(
                "Simpan", ButtonBar.ButtonData.OK_DONE);

        deadlineDialog.getDialogPane()
                .getButtonTypes()
                .addAll(saveButton, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.getChildren().addAll(
                new Label("Tanggal deadline:"),
                deadlinePicker);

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
            showAlert(Alert.AlertType.WARNING,
                    "Deadline Tidak Valid",
                    "Deadline harus menggunakan tanggal mendatang.");
            return;
        }

        Map<String, String> fields = new HashMap<>();

        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("officer_id", officerId);
        fields.put("description",
                descriptionAnswer.get().trim());
        fields.put("deadline",
                deadlineAnswer.get().toString() + " 23:59");

        sendForm("complaints/assign.php",
                fields, "Penugasan Pengaduan");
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
            showAlert(Alert.AlertType.WARNING,
                    "Tidak Bisa",
                    "Tindak lanjut hanya dapat dicatat pada "
                    + "status MENUNGGU_TINDAK_LANJUT atau "
                    + "SEDANG_DIPROSES.");
            return;
        }

        TextInputDialog descriptionDialog =
                new TextInputDialog();

        descriptionDialog.setTitle("Tindak Lanjut");
        descriptionDialog.setHeaderText(
                "Masukkan deskripsi tindak lanjut");
        descriptionDialog.setContentText("Deskripsi:");

        var descriptionAnswer =
                descriptionDialog.showAndWait();

        if (descriptionAnswer.isEmpty()
                || descriptionAnswer.get().trim().length() < 5) {
            showAlert(Alert.AlertType.WARNING,
                    "Peringatan",
                    "Deskripsi minimal 5 karakter.");
            return;
        }

        DatePicker deadlinePicker =
                new DatePicker(LocalDate.now().plusDays(7));

        Dialog<LocalDate> deadlineDialog = new Dialog<>();
        deadlineDialog.setTitle("Deadline Tindak Lanjut");
        deadlineDialog.setHeaderText("Pilih tanggal deadline");

        ButtonType saveButton = new ButtonType(
                "Simpan", ButtonBar.ButtonData.OK_DONE);

        deadlineDialog.getDialogPane()
                .getButtonTypes()
                .addAll(saveButton, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.getChildren().addAll(
                new Label("Tanggal deadline:"),
                deadlinePicker);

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
        fields.put("description",
                descriptionAnswer.get().trim());
        fields.put("deadline",
                deadlineAnswer.get().toString() + " 23:59");

        sendForm("complaints/followup.php",
                fields, "Tindak Lanjut");
    }

    // ================= MINTA KONFIRMASI =================

    private void requestConfirmation() {
        JsonObject selected = getSelectedComplaint();
        if (selected == null) {
            return;
        }

        String status = getValue(selected, "status");

        if (!"SEDANG_DIPROSES".equals(status)) {
            showAlert(Alert.AlertType.WARNING,
                    "Tidak Bisa Meminta Konfirmasi",
                    "Minta konfirmasi hanya dapat dilakukan pada "
                    + "pengaduan berstatus SEDANG_DIPROSES.");
            return;
        }

        TextInputDialog noteDialog = new TextInputDialog();
        noteDialog.setTitle("Minta Konfirmasi Penyelesaian");
        noteDialog.setHeaderText(
                "Masukkan catatan hasil penanganan untuk pelapor");
        noteDialog.setContentText("Catatan penanganan:");

        var answer = noteDialog.showAndWait();

        if (answer.isEmpty()) {
            return;
        }

        String note = answer.get().trim();

        if (note.length() < 5) {
            showAlert(Alert.AlertType.WARNING,
                    "Catatan Tidak Valid",
                    "Catatan hasil penanganan minimal 5 karakter.");
            return;
        }

        Map<String, String> fields = new HashMap<>();
        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("new_status", "MENUNGGU_KONFIRMASI");
        fields.put("note", note);

        sendForm("complaints/update_status.php",
                fields, "Permintaan Konfirmasi");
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
                "Masukkan tanggapan kepada pelapor");
        dialog.setContentText("Tanggapan:");

        var answer = dialog.showAndWait();

        if (answer.isEmpty()
                || answer.get().trim().length() < 5) {
            showAlert(Alert.AlertType.WARNING,
                    "Peringatan",
                    "Tanggapan minimal 5 karakter.");
            return;
        }

        Map<String, String> fields = new HashMap<>();
        fields.put("complaint_id", getValue(selected, "id"));
        fields.put("message", answer.get().trim());

        sendForm("complaints/respond.php",
                fields, "Tanggapan");
    }

    // ================= API FORM =================

    private void sendForm(
            String endpoint,
            Map<String, String> fields,
            String title) {

        try {
            HttpResponse<String> response =
                    ApiClient.postMultipart(endpoint, fields);

            JsonObject result = JsonParser.parseString(
                    response.body()).getAsJsonObject();

            if (isSuccess(result)) {
                showAlert(Alert.AlertType.INFORMATION,
                        title, getMessage(result));

                loadComplaints();

            } else {
                showAlert(Alert.AlertType.ERROR,
                        title + " Gagal", getMessage(result));
            }

        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Kesalahan Koneksi", ex.getMessage());
        }
    }

    // ================= HELPERS =================

    private JsonObject getSelectedComplaint() {
        JsonObject selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Peringatan",
                    "Pilih pengaduan terlebih dahulu.");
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
        if (object == null || !object.has(key)
                || object.get(key).isJsonNull()) {
            return "-";
        }

        return object.get(key).getAsString();
    }

    private int getArrayCount(JsonObject data, String key) {
        if (data == null || !data.has(key)
                || !data.get(key).isJsonArray()) {
            return 0;
        }

        return data.getAsJsonArray(key).size();
    }

    private Button actionButton(String text, String color) {
        Button button = new Button(text);
        button.setTextFill(Color.WHITE);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        button.setPadding(new Insets(10, 15, 10, 15));
        button.setStyle(
                "-fx-background-color: " + color + ";"
                + "-fx-background-radius: 6;"
                + "-fx-cursor: hand;");
        return button;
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
