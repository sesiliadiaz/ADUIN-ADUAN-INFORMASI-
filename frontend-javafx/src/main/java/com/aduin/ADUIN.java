
package com.aduin;

import com.aduin.view.CitizenDashboard;
import com.aduin.view.OfficerDashboard;
import com.aduin.view.AdminDashboard;
import com.aduin.service.ApiClient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.http.HttpResponse;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

public class ADUIN extends Application {

    private final String NAVY = "#173B63";
    private final String TEAL = "#2A9D8F";
    private final String BACKGROUND = "#EAF1F7";
    private final String TEXT = "#263445";

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Gunakan window normal agar title bar dan tombol Close Windows terlihat.
        stage.setFullScreen(false);
        stage.setMaximized(false);
        stage.setResizable(true);

        showLoginPage();
        stage.show();

        // Ukuran awal yang lebih sesuai untuk layar laptop.
        stage.setWidth(1100);
        stage.setHeight(680);
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.centerOnScreen();
    }

    // ================= LOGIN PAGE =================

    private void showLoginPage() {

        StackPane leftPanel = createBrandPanel();

        StackPane rightPanel = new StackPane();
        rightPanel.setPrefWidth(610);
        rightPanel.setMinWidth(490);
        rightPanel.setMaxWidth(Double.MAX_VALUE);
        rightPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#FFFFFF, #F1F6FA);"
        );

        Label welcome = new Label("Selamat Datang!");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 38));
        welcome.setTextFill(Color.web("#172F4C"));

        Label subtitle = new Label(
                "Silakan masuk ke akun ADUIN Anda"
        );
        subtitle.setFont(Font.font("Arial", 19));
        subtitle.setTextFill(Color.web("#65717E"));

        Label emailLabel = createLabel("Email");
        emailLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        TextField emailField = createTextField("Email");
        styleLoginField(emailField);
        HBox emailInput = createLoginInput("✉", emailField, null);

        Label passwordLabel = createLabel("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        PasswordField passwordField = createPasswordField(
                "Masukkan password Anda");
        TextField visiblePasswordField = createTextField(
                "Masukkan password Anda");
        styleLoginField(passwordField);
        styleLoginField(visiblePasswordField);
        visiblePasswordField.textProperty().bindBidirectional(
                passwordField.textProperty());
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        StackPane passwordInput = new StackPane(
                passwordField,
                visiblePasswordField);
        passwordInput.setAlignment(Pos.CENTER_LEFT);

        Button togglePassword = new Button("◉");
        togglePassword.setFocusTraversable(false);
        togglePassword.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-text-fill: #8793A0;"
                + "-fx-font-size: 19px;"
                + "-fx-cursor: hand;"
        );
        togglePassword.setOnAction(event -> {
            boolean showPassword = passwordField.isVisible();
            passwordField.setVisible(!showPassword);
            passwordField.setManaged(!showPassword);
            visiblePasswordField.setVisible(showPassword);
            visiblePasswordField.setManaged(showPassword);
            if (showPassword) {
                visiblePasswordField.requestFocus();
                visiblePasswordField.positionCaret(
                        visiblePasswordField.getText().length());
            } else {
                passwordField.requestFocus();
                passwordField.positionCaret(passwordField.getText().length());
            }
        });
        HBox passwordRow = createLoginInput(
                "▣", passwordInput, togglePassword);

        Button loginButton = createButton("LOGIN", NAVY);

        // Menjadikan Login sebagai tombol default agar Enter dapat menjalankan login.
        loginButton.setDefaultButton(true);

        // Enter pada email memindahkan fokus ke kolom password.
        emailField.setOnAction(event -> {
            if (passwordField.isVisible()) {
                passwordField.requestFocus();
            } else {
                visiblePasswordField.requestFocus();
            }
        });

        // Enter pada password langsung menjalankan proses login.
        passwordField.setOnAction(event -> loginButton.fire());
        visiblePasswordField.setOnAction(event -> loginButton.fire());

        loginButton.setPrefHeight(62);
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, "
                + "#173B63, #23698A);"
                + "-fx-background-radius: 12;"
                + "-fx-cursor: hand;"
                + "-fx-effect: dropshadow(gaussian, rgba(23,59,99,0.22), "
                + "14, 0.15, 0, 5);"
        );

        TextFlow registerLink = new TextFlow(
                createLinkText("Belum memiliki akun? "),
                createLinkText("Daftar di sini")
        );
        registerLink.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        registerLink.setStyle("-fx-cursor: hand;");

        loginButton.setOnAction(event -> {

            String email = emailField.getText().trim();
            String password = passwordField.isVisible()
                    ? passwordField.getText()
                    : visiblePasswordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Peringatan",
                        "Email dan password harus diisi."
                );
                return;
            }

            loginButton.setDisable(true);
            loginButton.setText("MEMPROSES...");

            Task<JsonObject> loginTask = new Task<>() {

                @Override
                protected JsonObject call() throws Exception {

                    JsonObject requestBody = new JsonObject();
                    requestBody.addProperty("email", email);
                    requestBody.addProperty("password", password);

                    HttpResponse<String> response = ApiClient.post(
                            "auth/login.php",
                            requestBody.toString()
                    );

                    return JsonParser.parseString(
                            response.body()
                    ).getAsJsonObject();
                }
            };

            loginTask.setOnSucceeded(e -> {

                loginButton.setDisable(false);
                loginButton.setText("LOGIN");

                JsonObject result = loginTask.getValue();

                boolean success = result.has("success")
                        && result.get("success").getAsBoolean();

                String message = result.has("message")
                        ? result.get("message").getAsString()
                        : "Terjadi kesalahan saat login.";

                if (!success) {
                    showAlert(
                            Alert.AlertType.ERROR,
                            "Login Gagal",
                            message
                    );
                    return;
                }

                try {

                    JsonObject data =
                            result.getAsJsonObject("data");

                    JsonObject user =
                            data.getAsJsonObject("user");

                    String id = user.get("id").getAsString();
                    String name = user.get("name").getAsString();
                    String role = user.get("role").getAsString();

                    switch (role) {

                        case "Citizen":

                            showAlert(
                                    Alert.AlertType.INFORMATION,
                                    "Login Berhasil",
                                    "Selamat datang, " + name + "!"
                            );

                            // Callback Logout Citizen
                            new CitizenDashboard(
                                    () -> showLoginPage()
                            ).show(primaryStage);

                            break;

                        case "Officer":

                            showAlert(
                                    Alert.AlertType.INFORMATION,
                                    "Login Berhasil",
                                    "Selamat datang, " + name + "!"
                            );

                            new OfficerDashboard(
                                    id,
                                    () -> showLoginPage()
                            ).show(primaryStage);

                            break;

                        case "Admin":

                            showAlert(
                                    Alert.AlertType.INFORMATION,
                                    "Login Berhasil",
                                    "Selamat datang, " + name + "!"
                            );

                            new AdminDashboard(
                                    () -> showLoginPage()
                            ).show(primaryStage);

                            break;

                        default:

                            showAlert(
                                    Alert.AlertType.ERROR,
                                    "Role Tidak Dikenali",
                                    "Role pengguna tidak valid."
                            );
                    }

                } catch (Exception ex) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Kesalahan Data",
                            "Respons login tidak dapat dibaca: "
                            + ex.getMessage()
                    );
                }
            });

            loginTask.setOnFailed(e -> {

                loginButton.setDisable(false);
                loginButton.setText("LOGIN");

                Throwable error = loginTask.getException();

                String detail = error != null
                        ? error.getMessage()
                        : "Tidak diketahui";

                showAlert(
                        Alert.AlertType.ERROR,
                        "Koneksi Gagal",
                        "Tidak dapat menghubungi backend ADUIN.\n"
                        + "Pastikan Apache dan MySQL Laragon berjalan.\n\n"
                        + detail
                );
            });

            Thread thread = new Thread(loginTask);
            thread.setDaemon(true);
            thread.start();
        });

        registerLink.setOnMouseClicked(event ->
                showRegisterPage()
        );

        Region spacer = new Region();
        Region bottomSpacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        Label footer = createFooter();
        footer.setFont(Font.font("Arial", 14));
        footer.setTextFill(Color.web("#84909B"));

        VBox form = new VBox(16,
                welcome,
                subtitle,
                spacer,
                emailLabel,
                emailInput,
                passwordLabel,
                passwordRow,
                loginButton,
                registerLink,
                bottomSpacer,
                footer);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(45, 90, 30, 90));
        form.setMaxWidth(900);
        form.setMinWidth(0);

        Pane decoration = createLoginDecoration();
        rightPanel.getChildren().addAll(decoration, form);
        StackPane.setAlignment(form, Pos.CENTER);

        showPage(leftPanel, rightPanel, "ADUIN - Login", 1100, 680);
    }

    private Text createLinkText(String value) {
        Text text = new Text(value);
        text.setFont(Font.font("Arial", 17));
        text.setFill(Color.web(TEAL));
        return text;
    }

    private void styleLoginField(TextInputControl field) {
        field.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background-insets: 0;"
                + "-fx-border-color: transparent;"
                + "-fx-padding: 8 2 8 2;"
                + "-fx-font-size: 17px;"
        );
    }

    private HBox createLoginInput(String icon, Node input, Node trailing) {
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", 22));
        iconLabel.setTextFill(Color.web("#8793A0"));
        iconLabel.setMinWidth(30);
        iconLabel.setAlignment(Pos.CENTER);

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 14, 8, 14));
        row.setMinHeight(58);
        row.setPrefHeight(58);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle(
                "-fx-background-color: rgba(255,255,255,0.92);"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #D1D8DF;"
                + "-fx-border-radius: 12;"
                + "-fx-border-width: 1.5;"
        );

        HBox.setHgrow(input, Priority.ALWAYS);
        row.getChildren().add(iconLabel);
        row.getChildren().add(input);
        if (trailing != null) {
            row.getChildren().add(trailing);
        }
        return row;
    }

    private Pane createLoginDecoration() {
        Pane decoration = new Pane();
        decoration.setMouseTransparent(true);

        addDecorationIcon(decoration, "✚", 570, 20, 54);
        addDecorationIcon(decoration, "⌂", 670, 70, 50);
        addDecorationIcon(decoration, "♧", 620, 150, 44);
        addDecorationIcon(decoration, "⌂", 15, 595, 48);
        addDecorationIcon(decoration, "♧", 90, 660, 42);
        addDecorationIcon(decoration, "✆", 175, 650, 46);
        return decoration;
    }

    private void addDecorationIcon(
            Pane pane, String glyph, double x, double y, double size) {
        Label icon = new Label(glyph);
        icon.setFont(Font.font("Arial", size));
        icon.setTextFill(Color.web("#8EA3B5", 0.2));
        icon.setLayoutX(x);
        icon.setLayoutY(y);
        pane.getChildren().add(icon);
    }

    // ================= REGISTER PAGE =================

    private void showRegisterPage() {

        StackPane leftPanel = createBrandPanel();

        VBox rightPanel = new VBox(10);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(25, 90, 25, 90));
        rightPanel.setMaxWidth(Double.MAX_VALUE);
        rightPanel.setPrefWidth(610);
        rightPanel.setMinWidth(490);
        rightPanel.setMaxWidth(Double.MAX_VALUE);
        rightPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#FFFFFF, #F1F6FA);"
        );

        Label title = new Label("Buat Akun Baru");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 27));
        title.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Daftarkan diri Anda sebagai masyarakat"
        );
        subtitle.setTextFill(Color.web("#778494"));

        Label nameLabel = createLabel("Nama Lengkap");
        TextField nameField = createTextField(
                "Masukkan nama lengkap"
        );

        Label emailLabel = createLabel("Email");
        TextField emailField = createTextField(
                "Masukkan email aktif"
        );

        Label passwordLabel = createLabel("Password");
        PasswordField passwordField = createPasswordField(
                "Buat password"
        );

        Label confirmLabel = createLabel("Konfirmasi Password");
        PasswordField confirmField = createPasswordField(
                "Masukkan ulang password"
        );

        Button registerButton = createButton(
                "DAFTAR SEKARANG", TEAL
        );

        Label loginLink = createLink(
                "Sudah memiliki akun? Masuk di sini"
        );

        registerButton.setOnAction(event -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();

            if (name.length() < 3 || name.length() > 100
                    || email.isEmpty()
                    || password.isEmpty() || confirm.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Peringatan",
                        "Nama harus 3-100 karakter dan semua kolom wajib diisi."
                );

            } else if (!email.contains("@")
                    || !email.contains(".")) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Email Tidak Valid",
                        "Masukkan alamat email yang valid."
                );

            } else if (password.length() < 8) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Password Tidak Valid",
                        "Password minimal terdiri dari 8 karakter."
                );

            } else if (!password.equals(confirm)) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Password Tidak Cocok",
                        "Konfirmasi password tidak sama."
                );

            } else {

                registerButton.setDisable(true);
                registerButton.setText("MEMPROSES...");

                Task<JsonObject> registerTask = new Task<>() {

                    @Override
                    protected JsonObject call() throws Exception {
                        JsonObject requestBody = new JsonObject();
                        requestBody.addProperty("name", name);
                        requestBody.addProperty("email", email);
                        requestBody.addProperty("password", password);
                        requestBody.addProperty(
                                "password_confirmation", confirm
                        );

                        HttpResponse<String> response = ApiClient.post(
                                "auth/register.php",
                                requestBody.toString()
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
                                    : "Registrasi gagal.");
                        }
                        return result;
                    }
                };

                registerTask.setOnSucceeded(done -> {
                    registerButton.setDisable(false);
                    registerButton.setText("DAFTAR SEKARANG");
                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Registrasi Berhasil",
                            registerTask.getValue().get("message").getAsString()
                    );
                    showLoginPage();
                });

                registerTask.setOnFailed(failed -> {
                    registerButton.setDisable(false);
                    registerButton.setText("DAFTAR SEKARANG");
                    Throwable error = registerTask.getException();
                    showAlert(
                            Alert.AlertType.ERROR,
                            "Registrasi Gagal",
                            error == null ? "Tidak dapat menghubungi backend."
                                    : error.getMessage()
                    );
                });

                Thread thread = new Thread(registerTask);
                thread.setDaemon(true);
                thread.start();
            }
        });

        loginLink.setOnMouseClicked(event ->
                showLoginPage()
        );

        Label footer = createFooter();

        rightPanel.getChildren().addAll(
                title,
                subtitle,
                nameLabel,
                nameField,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                confirmLabel,
                confirmField,
                registerButton,
                loginLink,
                footer
        );

        showPage(
                leftPanel,
                rightPanel,
                "ADUIN - Registrasi",
                1100,
                680
        );
    }

    // ================= BRAND PANEL =================

    private StackPane createBrandPanel() {

        StackPane panel = new StackPane();
        panel.setPrefWidth(490);
        panel.setMinWidth(490);
        panel.setMaxWidth(490);
        panel.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                + "#173B63 0%, #155B78 58%, #168A91 100%);"
        );

        Pane decoration = new Pane();
        decoration.setMouseTransparent(true);
        decoration.getChildren().addAll(
                createCircle(90, 50, 145, "#7DD9E0", 0.07),
                createCircle(90, 50, 112, "#A5E8EA", 0.08),
                createCircle(475, 790, 220, "#8BE0D8", 0.08),
                createCircle(470, 790, 185, "#A5E8EA", 0.12)
        );
        addBrandTile(decoration, "🚒", 36, 120);
        addBrandTile(decoration, "⚕", 140, 58);
        addBrandTile(decoration, "🚸", 282, 36);
        addBrandTile(decoration, "🏫", 374, 151);
        addBrandTile(decoration, "🚌", 44, 594);
        addBrandTile(decoration, "🌳", 141, 675);
        addBrandTile(decoration, "🏥", 278, 657);
        addBrandTile(decoration, "🚦", 375, 586);

        VBox content = new VBox(22);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(40, 58, 40, 70));
        content.setMaxWidth(Double.MAX_VALUE);

        Label logo = new Label("ADUIN  ◈");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        logo.setTextFill(Color.WHITE);

        Label tagline = new Label("Aduan & Informasi");
        tagline.setFont(Font.font("Arial", 28));
        tagline.setTextFill(Color.WHITE);

        Label description = new Label(
                "Sampaikan aspirasi dan pengaduanmu.\n"
                + "Pantau setiap proses tindak lanjut\n"
                + "secara transparan dalam satu platform."
        );

        description.setFont(Font.font("Arial", 18));
        description.setTextFill(Color.web("#DCE8F5"));
        description.setLineSpacing(10);

        Label accent = new Label(
                "TRANSPARAN • RESPONSIF • TERPERCAYA"
        );
        accent.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        accent.setTextFill(Color.web("#69D3C5"));
        accent.setPadding(new Insets(8, 14, 8, 14));
        accent.setStyle(
                "-fx-background-color: rgba(255,255,255,0.16);"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: rgba(255,255,255,0.28);"
                + "-fx-border-radius: 18;"
        );

        content.getChildren().addAll(
                logo,
                tagline,
                description,
                accent
        );

        panel.getChildren().addAll(decoration, content);
        StackPane.setAlignment(content, Pos.CENTER_LEFT);
        return panel;
    }

    private Circle createCircle(
            double x, double y, double radius, String color, double opacity) {
        Circle circle = new Circle(x, y, radius);
        circle.setFill(Color.web(color, opacity));
        circle.setStroke(Color.web("#A5E8EA", opacity + 0.08));
        circle.setStrokeWidth(1.5);
        return circle;
    }

    private void addBrandTile(Pane pane, String glyph, double x, double y) {
        StackPane tile = new StackPane();
        tile.setLayoutX(x);
        tile.setLayoutY(y);
        tile.setPrefSize(70, 70);
        tile.setStyle(
                "-fx-background-color: rgba(255,255,255,0.16);"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: rgba(255,255,255,0.36);"
                + "-fx-border-radius: 12;"
                + "-fx-border-width: 1.5;"
        );

        Label icon = new Label(glyph);
        icon.setFont(Font.font("Segoe UI Emoji", 30));
        tile.getChildren().add(icon);
        pane.getChildren().add(tile);
    }

    // ================= COMPONENT HELPERS =================

    private Label createLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setTextFill(Color.web(TEXT));

        return label;
    }

    private TextField createTextField(String prompt) {

        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(42);
        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
                "-fx-background-radius: 7;"
                + "-fx-border-radius: 7;"
                + "-fx-border-color: #D5DCE5;"
                + "-fx-padding: 10;"
        );

        return field;
    }

    private PasswordField createPasswordField(String prompt) {

        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setPrefHeight(42);
        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
                "-fx-background-radius: 7;"
                + "-fx-border-radius: 7;"
                + "-fx-border-color: #D5DCE5;"
                + "-fx-padding: 10;"
        );

        return field;
    }

    private Button createButton(String text, String color) {

        Button button = new Button(text);
        button.setPrefWidth(Double.MAX_VALUE);
        button.setPrefHeight(45);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setTextFill(Color.WHITE);

        button.setStyle(
                "-fx-background-color: linear-gradient(to right, "
                + color + ", #23698A);"
                + "-fx-background-radius: 12;"
                + "-fx-cursor: hand;"
        );

        return button;
    }

    private Label createLink(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", 13));
        label.setTextFill(Color.web(TEAL));
        label.setStyle("-fx-cursor: hand;");

        return label;
    }

    private Label createFooter() {

        Label footer = new Label("ADUIN - Aduan & Informasi");
        footer.setFont(Font.font("Arial", 14));
        footer.setTextFill(Color.web("#999999"));

        return footer;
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

    // ================= PAGE NAVIGATION =================

    private void showPage(
            Region leftPanel,
            Region rightPanel,
            String title,
            int width,
            int height
    ) {

        HBox root = new HBox(leftPanel, rightPanel);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        rightPanel.setMaxWidth(Double.MAX_VALUE);

        root.setBackground(
                new Background(
                        new BackgroundFill(
                                Color.web(BACKGROUND),
                                CornerRadii.EMPTY,
                                Insets.EMPTY
                        )
                )
        );

        Scene scene = new Scene(root, width, height);

        primaryStage.setTitle(title);
        primaryStage.setFullScreen(false);
        primaryStage.setMaximized(false);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
