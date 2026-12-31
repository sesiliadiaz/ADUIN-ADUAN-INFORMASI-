
package com.aduin.view;

import com.aduin.service.ApiClient;
import com.aduin.service.DashboardService;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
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

    private final ObservableList<JsonObject> users =
            FXCollections.observableArrayList();

    private final ObservableList<JsonObject> masterItems =
            FXCollections.observableArrayList();

    private Stage stage;
    private BorderPane root;

    private Label infoLabel;
    private Label totalValue;
    private Label pendingValue;
    private Label processValue;
    private Label completedValue;

    private TableView<JsonObject> complaintTable;
    private TableView<JsonObject> userTable;
    private TableView<JsonObject> masterTable;
    private ListView<String> activityList;
    private TextField userSearchField;
    private ComboBox<String> userRoleFilter;
    private Label userStatusLabel;
    private Label userPageLabel;
    private Button previousUsersButton;
    private Button nextUsersButton;
    private int userPage = 1;
    private int userTotalPages = 1;
    private ComboBox<String> masterEntityFilter;
    private TextField masterSearchField;
    private Label masterStatusLabel;
    private Label masterPageLabel;
    private Button previousMasterButton;
    private Button nextMasterButton;
    private int masterPage = 1;
    private int masterTotalPages = 1;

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
        root.setTop(createHeader());
        showDashboardPage();

        stage.setTitle("ADUIN - Dashboard Admin");
        stage.setScene(new Scene(root, 1200, 780));
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.show();

        loadComplaints();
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

        Separator separator = new Separator();
        separator.setStyle("-fx-opacity: 0.55;");

        Button dashboardButton = menuButton("▦", "Dashboard");
        dashboardButton.setOnAction(e -> {
            showDashboardPage();
            loadComplaints();
        });

        Button usersButton = menuButton("♙", "Manajemen Pengguna");
        usersButton.setOnAction(e -> {
            showUsersPage();
            loadUsers(1);
        });

        Button masterDataButton = menuButton("▤", "Data Master");
        masterDataButton.setOnAction(e -> showMasterDataPage());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutButton = menuButton("↪", "Logout");
        logoutButton.setOnAction(e -> {
            ApiClient.clearSession();
            onLogout.run();
        });

        sidebar.getChildren().addAll(
                brand, separator, dashboardButton, usersButton,
                masterDataButton, spacer, logoutButton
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

        Label role = new Label("Administrator  |  Admin");
        role.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        role.setTextFill(Color.web(NAVY));

        Label dropdown = new Label("⌄");
        dropdown.setFont(Font.font("Arial", 17));
        dropdown.setTextFill(Color.web("#71808D"));

        header.getChildren().addAll(userIcon, role, dropdown);
        return header;
    }

    private void setScrollableContent(VBox content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setFitToHeight(false);
        scroll.setStyle(
                "-fx-background: " + BACKGROUND + ";"
                + "-fx-background-color: " + BACKGROUND + ";"
        );
        root.setCenter(scroll);
    }

    // ================= DASHBOARD PAGE =================

    private void showDashboardPage() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(32, 34, 36, 34));
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#F5F8FA, #EDF3F7);"
        );

        Label title = new Label("Dashboard Admin");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        title.setTextFill(Color.web("#142C43"));

        Label subtitle = new Label(
                "Pantau seluruh pengaduan yang masuk ke ADUIN."
        );

        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setTextFill(Color.web("#657583"));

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
                        "#D69B36"
                ),
                createStatCard(
                        "Sedang Diproses",
                        processValue,
                        "#D69B36"
                ),
                createStatCard(
                        "Selesai",
                        completedValue,
                        TEAL
                )
        );

        infoLabel = new Label("Memuat data pengaduan...");
        infoLabel.setTextFill(Color.web(TEXT));

        Label activityHeading = new Label("Riwayat Aktivitas Terbaru");
        activityHeading.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        activityHeading.setTextFill(Color.web(NAVY));

        activityList = new ListView<>();
        activityList.setPlaceholder(new Label("Belum ada aktivitas."));
        activityList.setPrefHeight(130);
        activityList.setMaxHeight(160);

        complaintTable = new TableView<>();
        complaintTable.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 13;"
                + "-fx-border-color: #E1E8EE;"
                + "-fx-border-radius: 13;"
        );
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

        complaintTable.getColumns().add(idColumn);
        complaintTable.getColumns().add(titleColumn);
        complaintTable.getColumns().add(categoryColumn);
        complaintTable.getColumns().add(institutionColumn);
        complaintTable.getColumns().add(statusColumn);
        complaintTable.getColumns().add(dateColumn);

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
                activityHeading,
                activityList,
                refreshButton
        );

        VBox.setVgrow(complaintTable, Priority.ALWAYS);

        setScrollableContent(content);
    }

    // ================= USER MANAGEMENT PAGE =================

    private void showUsersPage() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(32, 34, 36, 34));
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#F5F8FA, #EDF3F7);"
        );

        Label title = new Label("Manajemen Pengguna");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        title.setTextFill(Color.web("#142C43"));

        Label subtitle = new Label(
                "Kelola akun petugas dan administrator ADUIN."
        );

        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setTextFill(Color.web("#657583"));

        Label description = new Label(
                "Cari, filter, dan kelola akun masyarakat, petugas, serta administrator."
        );

        description.setTextFill(Color.web(TEXT));

        userSearchField = new TextField();
        userSearchField.setPromptText("Cari nama atau email");
        userSearchField.setMaxWidth(Double.MAX_VALUE);

        userRoleFilter = new ComboBox<>();
        userRoleFilter.getItems().addAll(
                "Semua role", "Citizen", "Officer", "Admin"
        );
        userRoleFilter.setValue("Semua role");

        Button searchButton = new Button("Cari");
        Button refreshButton = new Button("Muat Ulang");
        HBox filters = new HBox(
                10, userSearchField, userRoleFilter, searchButton, refreshButton
        );
        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(userSearchField, Priority.ALWAYS);

        userTable = new TableView<>();
        userTable.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 13;"
                + "-fx-border-color: #E1E8EE;"
                + "-fx-border-radius: 13;"
        );
        userTable.setItems(users);

        userTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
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

        TableColumn<JsonObject, String> roleColumn =
                new TableColumn<>("Role");

        roleColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "role")
                )
        );

        TableColumn<JsonObject, String> institutionColumn =
                new TableColumn<>("Instansi");

        institutionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "institution_name")
                )
        );

        TableColumn<JsonObject, String> createdColumn =
                new TableColumn<>("Dibuat");

        createdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getValue(data.getValue(), "created_at")
                )
        );

        userTable.getColumns().add(idColumn);
        userTable.getColumns().add(nameColumn);
        userTable.getColumns().add(emailColumn);
        userTable.getColumns().add(roleColumn);
        userTable.getColumns().add(institutionColumn);
        userTable.getColumns().add(createdColumn);

        Button addButton = new Button("Tambah Pengguna");
        Button editButton = new Button("Edit Pengguna");
        Button deleteButton = new Button("Hapus Pengguna");

        addButton.setStyle(
                "-fx-background-color: " + TEAL + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );

        editButton.setStyle(
                "-fx-background-color: " + NAVY + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );

        deleteButton.setStyle(
                "-fx-background-color: #B23B3B;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );

        addButton.setOnAction(e -> showAddUserDialog());
        editButton.setOnAction(e -> showEditUserDialog());
        deleteButton.setOnAction(e -> confirmDeleteUser());
        editButton.setDisable(true);
        deleteButton.setDisable(true);
        userTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> {
                    editButton.setDisable(selected == null);
                    deleteButton.setDisable(selected == null);
                }
        );

        ButtonBar actions = new ButtonBar();
        actions.getButtons().addAll(addButton, editButton, deleteButton);

        userStatusLabel = new Label("Memuat pengguna...");
        userStatusLabel.setTextFill(Color.web(TEXT));

        previousUsersButton = new Button("Sebelumnya");
        nextUsersButton = new Button("Berikutnya");
        userPageLabel = new Label("Halaman 1 dari 1");
        HBox pagination = new HBox(
                10, previousUsersButton, userPageLabel, nextUsersButton
        );
        pagination.setAlignment(Pos.CENTER_RIGHT);
        previousUsersButton.setDisable(true);
        nextUsersButton.setDisable(true);
        previousUsersButton.setOnAction(e -> loadUsers(userPage - 1));
        nextUsersButton.setOnAction(e -> loadUsers(userPage + 1));

        searchButton.setOnAction(e -> loadUsers(1));
        refreshButton.setOnAction(e -> loadUsers(userPage));
        userSearchField.setOnAction(e -> loadUsers(1));
        userRoleFilter.setOnAction(e -> loadUsers(1));

        content.getChildren().addAll(
                title,
                subtitle,
                description,
                filters,
                actions,
                userStatusLabel,
                userTable,
                pagination
        );

        VBox.setVgrow(userTable, Priority.ALWAYS);

        setScrollableContent(content);
    }

    // ================= MASTER DATA =================

    private void showMasterDataPage() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(32, 34, 36, 34));
        content.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#F5F8FA, #EDF3F7);"
        );

        Label title = new Label("Master Data");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        title.setTextFill(Color.web("#142C43"));

        Label subtitle = new Label(
                "Kelola kategori pengaduan, instansi, dan wilayah."
        );
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setTextFill(Color.web("#657583"));

        masterEntityFilter = new ComboBox<>();
        masterEntityFilter.getItems().addAll(
                "Kategori", "Instansi", "Wilayah"
        );
        masterEntityFilter.setValue("Kategori");

        masterSearchField = new TextField();
        masterSearchField.setPromptText("Cari data master");
        HBox.setHgrow(masterSearchField, Priority.ALWAYS);

        Button searchButton = new Button("Cari");
        Button refreshButton = new Button("Muat Ulang");
        FlowPane filters = new FlowPane(
                10, 10, masterEntityFilter, masterSearchField,
                searchButton, refreshButton
        );
        filters.setAlignment(Pos.CENTER_LEFT);

        masterTable = new TableView<>();
        masterTable.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 13;"
                + "-fx-border-color: #E1E8EE;"
                + "-fx-border-radius: 13;"
        );
        masterTable.setItems(masterItems);
        masterTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        masterTable.setPrefHeight(420);
        configureMasterColumns();

        Button addButton = new Button("Tambah");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Hapus");
        addButton.setStyle(
                "-fx-background-color: " + TEAL + ";"
                + "-fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );
        editButton.setStyle(
                "-fx-background-color: " + NAVY + ";"
                + "-fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );
        deleteButton.setStyle(
                "-fx-background-color: #B23B3B;"
                + "-fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
        );
        editButton.setDisable(true);
        deleteButton.setDisable(true);
        masterTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> {
                    editButton.setDisable(selected == null);
                    deleteButton.setDisable(selected == null);
                }
        );
        addButton.setOnAction(event -> showMasterDataDialog(false));
        editButton.setOnAction(event -> showMasterDataDialog(true));
        deleteButton.setOnAction(event -> confirmDeleteMasterData());
        ButtonBar actions = new ButtonBar();
        actions.getButtons().addAll(addButton, editButton, deleteButton);

        masterStatusLabel = new Label("Memuat data master...");
        masterStatusLabel.setTextFill(Color.web(TEXT));
        previousMasterButton = new Button("Sebelumnya");
        nextMasterButton = new Button("Berikutnya");
        masterPageLabel = new Label("Halaman 1 dari 1");
        HBox pagination = new HBox(
                10, previousMasterButton, masterPageLabel, nextMasterButton
        );
        pagination.setAlignment(Pos.CENTER_RIGHT);

        previousMasterButton.setDisable(true);
        nextMasterButton.setDisable(true);
        previousMasterButton.setOnAction(event -> loadMasterData(masterPage - 1));
        nextMasterButton.setOnAction(event -> loadMasterData(masterPage + 1));
        masterEntityFilter.setOnAction(event -> {
            configureMasterColumns();
            loadMasterData(1);
        });
        searchButton.setOnAction(event -> loadMasterData(1));
        refreshButton.setOnAction(event -> loadMasterData(masterPage));
        masterSearchField.setOnAction(event -> loadMasterData(1));

        content.getChildren().addAll(
                title, subtitle, filters, actions, masterStatusLabel,
                masterTable, pagination
        );
        VBox.setVgrow(masterTable, Priority.ALWAYS);
        setScrollableContent(content);
        loadMasterData(1);
    }

    private String selectedMasterEntity() {
        return switch (masterEntityFilter.getValue()) {
            case "Instansi" -> "institution";
            case "Wilayah" -> "region";
            default -> "category";
        };
    }

    private void configureMasterColumns() {
        if (masterTable == null) {
            return;
        }
        masterTable.getColumns().clear();
        addMasterColumn("ID", "id");
        switch (selectedMasterEntity()) {
            case "institution" -> {
                addMasterColumn("Nama Instansi", "institution_name");
                addMasterColumn("Tingkat Pemerintahan", "government_level");
                addMasterColumn("Wilayah", "region_label");
            }
            case "region" -> {
                addMasterColumn("Desa/Kelurahan", "village");
                addMasterColumn("Kecamatan", "district");
                addMasterColumn("Kota/Kabupaten", "city");
                addMasterColumn("Provinsi", "province");
            }
            default -> {
                addMasterColumn("Nama Kategori", "category_name");
                addMasterColumn("Deskripsi", "description");
            }
        }
    }

    private void addMasterColumn(String title, String key) {
        TableColumn<JsonObject, String> column =
                new TableColumn<>(title);
        column.setCellValueFactory(data -> {
            JsonObject row = data.getValue();
            if ("region_label".equals(key)) {
                String city = getValue(row, "city");
                String province = getValue(row, "province");
                return new SimpleStringProperty(
                        "-".equals(city) && "-".equals(province)
                                ? "-" : city + ", " + province
                );
            }
            return new SimpleStringProperty(getValue(row, key));
        });
        masterTable.getColumns().add(column);
    }

    private void loadMasterData(int page) {
        if (masterTable == null) {
            return;
        }
        masterPage = Math.max(1, page);
        masterItems.clear();
        masterStatusLabel.setText("Memuat data master...");
        String entity = selectedMasterEntity();
        String query = URLEncoder.encode(
                masterSearchField.getText().trim(),
                StandardCharsets.UTF_8
        );
        String endpoint = "master/list.php?entity=" + entity
                + "&q=" + query + "&page=" + masterPage
                + "&per_page=50";

        Task<JsonObject> task = new Task<>() {
            @Override
            protected JsonObject call() throws Exception {
                HttpResponse<String> response = ApiClient.get(endpoint);
                JsonObject result = JsonParser.parseString(
                        response.body()
                ).getAsJsonObject();
                if (response.statusCode() < 200
                        || response.statusCode() >= 300
                        || !result.has("success")
                        || !result.get("success").getAsBoolean()) {
                    throw new Exception(result.has("message")
                            ? result.get("message").getAsString()
                            : "Gagal memuat data master.");
                }
                return result.getAsJsonObject("data");
            }
        };
        task.setOnSucceeded(event -> {
            JsonObject data = task.getValue();
            for (JsonElement element : data.getAsJsonArray("items")) {
                if (element.isJsonObject()) {
                    masterItems.add(element.getAsJsonObject());
                }
            }
            JsonObject pagination = data.getAsJsonObject("pagination");
            masterPage = getIntValue(pagination, "page", 1);
            masterTotalPages = getIntValue(pagination, "total_pages", 1);
            int total = getIntValue(pagination, "total", masterItems.size());
            masterStatusLabel.setText("Jumlah data ditemukan: " + total);
            masterPageLabel.setText(
                    "Halaman " + masterPage + " dari " + masterTotalPages
            );
            previousMasterButton.setDisable(masterPage <= 1);
            nextMasterButton.setDisable(masterPage >= masterTotalPages);
        });
        task.setOnFailed(event ->
                masterStatusLabel.setText(
                        "Gagal memuat data master: "
                        + task.getException().getMessage()
                )
        );
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void showMasterDataDialog(boolean editing) {
        JsonObject selected = editing
                ? masterTable.getSelectionModel().getSelectedItem() : null;
        if (editing && selected == null) {
            return;
        }

        String entity = selectedMasterEntity();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Edit Data Master" : "Tambah Data Master");
        dialog.setHeaderText(editing ? "Perbarui data" : "Isi data baru");
        ButtonType saveButton = new ButtonType(
                "Simpan", ButtonBar.ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        Map<String, Control> fields = new HashMap<>();
        ComboBox<String> regionBox = null;
        Map<String, String> regionIds = new HashMap<>();

        if ("category".equals(entity)) {
            addMasterTextField(grid, fields, selected, "category_name", "Nama kategori", 0);
            TextArea description = new TextArea(
                    editing ? getOptionalValue(selected, "description") : ""
            );
            description.setPromptText("Deskripsi (opsional)");
            description.setWrapText(true);
            grid.add(new Label("Deskripsi"), 0, 1);
            grid.add(description, 1, 1);
            fields.put("description", description);
        } else if ("institution".equals(entity)) {
            addMasterTextField(grid, fields, selected, "institution_name", "Nama instansi", 0);
            addMasterTextField(grid, fields, selected, "government_level", "Tingkat pemerintahan", 1);
            regionBox = new ComboBox<>();
            regionBox.setPromptText("Wilayah (opsional)");
            regionBox.setMaxWidth(Double.MAX_VALUE);
            grid.add(new Label("Wilayah"), 0, 2);
            grid.add(regionBox, 1, 2);
            loadRegionChoices(
                    regionBox, regionIds,
                    editing ? getOptionalValue(selected, "region_id") : ""
            );
        } else {
            addMasterTextField(grid, fields, selected, "village", "Desa/Kelurahan", 0);
            addMasterTextField(grid, fields, selected, "district", "Kecamatan", 1);
            addMasterTextField(grid, fields, selected, "city", "Kota/Kabupaten", 2);
            addMasterTextField(grid, fields, selected, "province", "Provinsi", 3);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(460);
        ComboBox<String> finalRegionBox = regionBox;
        dialog.showAndWait().ifPresent(button -> {
            if (button != saveButton) {
                return;
            }
            JsonObject body = new JsonObject();
            body.addProperty("entity", entity);
            if (editing) {
                body.addProperty("id", getValue(selected, "id"));
            }
            for (Map.Entry<String, Control> entry : fields.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() instanceof TextArea textArea
                        ? textArea.getText().trim()
                        : ((TextField) entry.getValue()).getText().trim();
                body.addProperty(key, value);
            }
            if ("institution".equals(entity)) {
                String regionId = finalRegionBox == null
                        ? null : regionIds.get(finalRegionBox.getValue());
                if (regionId == null && editing) {
                    regionId = getOptionalValue(selected, "region_id");
                }
                body.addProperty(
                        "region_id", regionId == null ? "" : regionId
                );
            }
            sendMasterMutation(
                    editing ? "master/update.php" : "master/create.php",
                    body,
                    editing ? "Data master berhasil diperbarui"
                            : "Data master berhasil ditambahkan"
            );
        });
    }

    private void addMasterTextField(
            GridPane grid,
            Map<String, Control> fields,
            JsonObject selected,
            String key,
            String label,
            int row
    ) {
        TextField field = new TextField(
                selected == null ? "" : getOptionalValue(selected, key)
        );
        field.setPromptText(label);
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        fields.put(key, field);
    }

    private void loadRegionChoices(
            ComboBox<String> combo,
            Map<String, String> regionIds,
            String selectedId
    ) {
        Task<JsonArray> task = new Task<>() {
            @Override
            protected JsonArray call() throws Exception {
                HttpResponse<String> response = ApiClient.get(
                        "master/list.php?entity=region&page=1&per_page=100"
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
                            : "Gagal memuat pilihan wilayah.");
                }
                return result.getAsJsonObject("data").getAsJsonArray("items");
            }
        };
        task.setOnSucceeded(event -> {
            combo.getItems().add("Tanpa wilayah");
            regionIds.put("Tanpa wilayah", "");
            if (selectedId.isEmpty()) {
                combo.setValue("Tanpa wilayah");
            }
            for (JsonElement element : task.getValue()) {
                JsonObject region = element.getAsJsonObject();
                String label = getValue(region, "village") + ", "
                        + getValue(region, "district") + ", "
                        + getValue(region, "city") + ", "
                        + getValue(region, "province") + " (#"
                        + getValue(region, "id") + ")";
                combo.getItems().add(label);
                regionIds.put(label, getValue(region, "id"));
                if (getValue(region, "id").equals(selectedId)) {
                    combo.setValue(label);
                }
            }
        });
        task.setOnFailed(event ->
                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal Memuat Wilayah",
                        task.getException().getMessage()
                )
        );
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void confirmDeleteMasterData() {
        JsonObject selected = masterTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Hapus Data Master");
        confirmation.setHeaderText("Hapus data terpilih?");
        confirmation.setContentText(selectedMasterSummary(selected));
        confirmation.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait().ifPresent(button -> {
            if (button == ButtonType.YES) {
                JsonObject body = new JsonObject();
                body.addProperty("entity", selectedMasterEntity());
                body.addProperty("id", getValue(selected, "id"));
                sendMasterMutation(
                        "master/delete.php", body, "Data master berhasil dihapus"
                );
            }
        });
    }

    private String selectedMasterSummary(JsonObject row) {
        return switch (selectedMasterEntity()) {
            case "institution" -> getValue(row, "institution_name");
            case "region" -> getValue(row, "village") + ", "
                    + getValue(row, "district") + ", "
                    + getValue(row, "city") + ", "
                    + getValue(row, "province");
            default -> getValue(row, "category_name");
        };
    }

    private void sendMasterMutation(
            String endpoint,
            JsonObject body,
            String successMessage
    ) {
        Task<JsonObject> task = new Task<>() {
            @Override
            protected JsonObject call() throws Exception {
                HttpResponse<String> response =
                        ApiClient.post(endpoint, body.toString());
                JsonObject result = JsonParser.parseString(
                        response.body()
                ).getAsJsonObject();
                if (response.statusCode() < 200
                        || response.statusCode() >= 300
                        || !result.has("success")
                        || !result.get("success").getAsBoolean()) {
                    throw new Exception(result.has("message")
                            ? result.get("message").getAsString()
                            : "Operasi data master gagal.");
                }
                return result;
            }
        };
        task.setOnSucceeded(event -> {
            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    getValue(task.getValue(), "message")
            );
            loadMasterData(masterPage);
        });
        task.setOnFailed(event ->
                showAlert(
                        Alert.AlertType.ERROR,
                        "Operasi Gagal",
                        task.getException() == null
                                ? "Operasi data master gagal."
                                : task.getException().getMessage()
                )
        );
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ================= LOAD USERS =================

    private void loadUsers(int page) {

        if (userTable == null) {
            return;
        }

        userPage = Math.max(1, page);
        users.clear();
        userStatusLabel.setText("Memuat pengguna...");
        String search = URLEncoder.encode(
                userSearchField.getText().trim(),
                StandardCharsets.UTF_8
        );
        String selectedRole = userRoleFilter.getValue();
        String role = "Semua role".equals(selectedRole) ? "" : selectedRole;
        String encodedRole = URLEncoder.encode(role, StandardCharsets.UTF_8);
        String endpoint = "users/list.php?q=" + search
                + "&role=" + encodedRole
                + "&page=" + userPage
                + "&per_page=50";

        Task<JsonObject> task = new Task<>() {
            @Override
            protected JsonObject call() throws Exception {
                HttpResponse<String> response = ApiClient.get(endpoint);
                JsonObject result = JsonParser.parseString(
                        response.body()
                ).getAsJsonObject();
                if (response.statusCode() < 200
                        || response.statusCode() >= 300
                        || !result.has("success")
                        || !result.get("success").getAsBoolean()) {
                    throw new Exception(result.has("message")
                            ? result.get("message").getAsString()
                            : "Gagal memuat daftar pengguna.");
                }
                return result.getAsJsonObject("data");
            }
        };

        task.setOnSucceeded(event -> {
            JsonObject data = task.getValue();
            JsonArray items = data.getAsJsonArray("items");
            for (JsonElement item : items) {
                if (item.isJsonObject()) {
                    users.add(item.getAsJsonObject());
                }
            }

            JsonObject pagination = data.getAsJsonObject("pagination");
            userPage = getIntValue(pagination, "page", 1);
            userTotalPages = getIntValue(pagination, "total_pages", 1);
            int total = getIntValue(pagination, "total", users.size());
            userStatusLabel.setText("Jumlah pengguna ditemukan: " + total);
            userPageLabel.setText(
                    "Halaman " + userPage + " dari " + userTotalPages
            );
            previousUsersButton.setDisable(userPage <= 1);
            nextUsersButton.setDisable(userPage >= userTotalPages);
        });

        task.setOnFailed(event ->
                userStatusLabel.setText(
                        "Gagal memuat pengguna: "
                        + task.getException().getMessage()
                )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void showEditUserDialog() {
        JsonObject selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Pengguna");
        dialog.setHeaderText("Perbarui data akun");

        ButtonType saveButton = new ButtonType(
                "Simpan", ButtonBar.ButtonData.OK_DONE
        );
        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );

        TextField nameField = new TextField(getValue(selected, "name"));
        TextField emailField = new TextField(getValue(selected, "email"));
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("Citizen", "Officer", "Admin");
        roleCombo.setValue(getValue(selected, "role"));

        ComboBox<String> institutionCombo = new ComboBox<>();
        institutionCombo.setPromptText("Pilih instansi");
        institutionCombo.setMaxWidth(Double.MAX_VALUE);
        Map<String, String> institutionIds = new HashMap<>();
        loadInstitutionChoices(institutionCombo, institutionIds);

        String currentInstitutionId = getValue(selected, "institution_id");
        for (Map.Entry<String, String> entry : institutionIds.entrySet()) {
            if (entry.getValue().equals(currentInstitutionId)) {
                institutionCombo.setValue(entry.getKey());
                break;
            }
        }

        institutionCombo.setDisable(!"Officer".equals(roleCombo.getValue()));
        roleCombo.setOnAction(event -> {
            boolean officer = "Officer".equals(roleCombo.getValue());
            institutionCombo.setDisable(!officer);
            if (!officer) {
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
        grid.add(new Label("Role"), 0, 2);
        grid.add(roleCombo, 1, 2);
        grid.add(new Label("Instansi"), 0, 3);
        grid.add(institutionCombo, 1, 3);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(440);

        dialog.showAndWait().ifPresent(button -> {
            if (button != saveButton) {
                return;
            }

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String role = roleCombo.getValue();
            if (name.length() < 3 || name.length() > 100 || email.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validasi",
                        "Nama harus 3-100 karakter dan email wajib diisi."
                );
                return;
            }
            if ("Officer".equals(role) && institutionCombo.getValue() == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validasi",
                        "Pilih instansi untuk petugas."
                );
                return;
            }

            JsonObject fields = new JsonObject();
            fields.addProperty("id", getValue(selected, "id"));
            fields.addProperty("name", name);
            fields.addProperty("email", email);
            fields.addProperty("role", role);
            if ("Officer".equals(role)) {
                fields.addProperty(
                        "institution_id",
                        institutionIds.get(institutionCombo.getValue())
                );
            }
            updateUser(fields);
        });
    }

    private void confirmDeleteUser() {
        JsonObject selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Hapus Pengguna");
        confirmation.setHeaderText("Hapus akun ini?");
        confirmation.setContentText(
                getValue(selected, "name") + " (" + getValue(selected, "email") + ")"
        );
        confirmation.getButtonTypes().setAll(
                ButtonType.YES, ButtonType.NO
        );
        confirmation.showAndWait().ifPresent(button -> {
            if (button == ButtonType.YES) {
                JsonObject fields = new JsonObject();
                fields.addProperty("id", getValue(selected, "id"));
                deleteUser(fields);
            }
        });
    }

    private void updateUser(JsonObject fields) {
        sendUserMutation("users/update.php", fields, "Pengguna berhasil diperbarui");
    }

    private void deleteUser(JsonObject fields) {
        sendUserMutation("users/delete.php", fields, "Pengguna berhasil dihapus");
    }

    private void sendUserMutation(
            String endpoint,
            JsonObject fields,
            String successTitle
    ) {
        Task<JsonObject> task = new Task<>() {
            @Override
            protected JsonObject call() throws Exception {
                HttpResponse<String> response =
                        ApiClient.post(endpoint, fields.toString());
                JsonObject result = JsonParser.parseString(
                        response.body()
                ).getAsJsonObject();
                if (response.statusCode() < 200
                        || response.statusCode() >= 300
                        || !result.has("success")
                        || !result.get("success").getAsBoolean()) {
                    throw new Exception(result.has("message")
                            ? result.get("message").getAsString()
                            : "Permintaan gagal.");
                }
                return result;
            }
        };

        task.setOnSucceeded(event -> {
            showAlert(
                    Alert.AlertType.INFORMATION,
                    successTitle,
                    getValue(task.getValue(), "message")
            );
            loadUsers(1);
        });
        task.setOnFailed(event ->
                showAlert(
                        Alert.AlertType.ERROR,
                        "Gagal",
                        task.getException() == null
                                ? "Permintaan gagal."
                                : task.getException().getMessage()
                )
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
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

                String label = name + " (#" + id + ")";
                combo.getItems().add(label);
                institutionIds.put(label, id);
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

                loadUsers(1);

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

        // Warna angka dipaksa melalui CSS inline agar konsisten
        // dengan kartu statistik pada Dashboard Officer dan Citizen.
        value.setFont(Font.font("Arial", FontWeight.BOLD, 34));
        value.setTextFill(Color.web(color));
        value.setStyle("-fx-text-fill: " + color + ";");

        String iconText = switch (title) {
            case "Total Pengaduan" -> "▱";
            case "Menunggu Verifikasi" -> "◷";
            case "Sedang Diproses" -> "↻";
            case "Selesai" -> "✓";
            default -> "⊗";
        };

        Label icon = new Label(iconText);
        icon.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        icon.setTextFill(Color.web(color));
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(42, 42);
        icon.setStyle(
                "-fx-text-fill: " + color + ";"
                + "-fx-background-color: " + iconBackground(color) + ";"
                + "-fx-background-radius: 11;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox valueRow = new HBox(value, spacer, icon);
        valueRow.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(title);
        name.setFont(Font.font("Arial", 14));
        name.setTextFill(Color.web(TEXT));
        name.setWrapText(true);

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

    // ================= LOAD COMPLAINTS =================

    private void loadComplaints() {

        if (infoLabel == null || complaintTable == null) {
            return;
        }

        infoLabel.setText("Memuat data pengaduan...");
        complaints.clear();
        loadDashboardStats();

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

            for (JsonElement element : items) {

                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject complaint = element.getAsJsonObject();

                complaints.add(complaint);
            }

            infoLabel.setText(
                    "Pengaduan pada halaman ini: "
                    + complaints.size()
            );

        } catch (Exception ex) {

            infoLabel.setText(
                    "Koneksi gagal: " + ex.getMessage()
            );
        }
    }

    private void loadDashboardStats() {
        Task<JsonObject> task = new Task<>() {
            @Override
            protected JsonObject call() throws Exception {
                return DashboardService.fetchAdminDashboardData();
            }
        };

        task.setOnSucceeded(event -> {
            JsonObject data = task.getValue();
            JsonObject byStatus = data.getAsJsonObject("by_status");
            totalValue.setText(getValue(data, "total_complaints"));
            pendingValue.setText(statusCount(byStatus, "MENUNGGU_VERIFIKASI"));
            processValue.setText(String.valueOf(
                    statusCountNumber(byStatus, "MENUNGGU_TINDAK_LANJUT")
                    + statusCountNumber(byStatus, "SEDANG_DIPROSES")
                    + statusCountNumber(byStatus, "MENUNGGU_KONFIRMASI")
            ));
            completedValue.setText(statusCount(byStatus, "SELESAI"));

            activityList.getItems().clear();
            JsonArray activities = data.getAsJsonArray("recent_activity");
            for (JsonElement element : activities) {
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject activity = element.getAsJsonObject();
                activityList.getItems().add(
                        "#" + getValue(activity, "complaint_id") + " "
                        + getValue(activity, "title") + " | "
                        + getValue(activity, "previous_status") + " -> "
                        + getValue(activity, "new_status") + " | "
                        + getValue(activity, "changed_by_name") + " | "
                        + getValue(activity, "changed_at")
                );
            }
        });

        task.setOnFailed(event -> {
            activityList.getItems().setAll(
                    "Gagal memuat statistik dan aktivitas: "
                    + task.getException().getMessage()
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private int statusCountNumber(JsonObject statuses, String status) {
        if (statuses == null || !statuses.has(status)
                || statuses.get(status).isJsonNull()) {
            return 0;
        }
        return statuses.get(status).getAsInt();
    }

    private String statusCount(JsonObject statuses, String status) {
        return String.valueOf(statusCountNumber(statuses, status));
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

    private String getOptionalValue(JsonObject object, String key) {
        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {
            return "";
        }
        return object.get(key).getAsString();
    }

    private int getIntValue(JsonObject object, String key, int fallback) {
        try {
            return object.get(key).getAsInt();
        } catch (Exception ex) {
            return fallback;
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
