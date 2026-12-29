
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
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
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
        showLoginPage();
        stage.show();
    }

    // ================= LOGIN PAGE =================

    private void showLoginPage() {

        VBox leftPanel = createBrandPanel();

        VBox rightPanel = new VBox(15);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(45, 65, 45, 65));
        rightPanel.setPrefWidth(550);
        rightPanel.setStyle("-fx-background-color: white;");

        Label welcome = new Label("Selamat Datang!");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 27));
        welcome.setTextFill(Color.web(NAVY));

        Label subtitle = new Label(
                "Silakan masuk ke akun ADUIN Anda"
        );
        subtitle.setTextFill(Color.web("#778494"));

        Label emailLabel = createLabel("Email");
        TextField emailField = createTextField(
                "Masukkan email Anda"
        );

        Label passwordLabel = createLabel("Password");
        PasswordField passwordField = createPasswordField(
                "Masukkan password Anda"
        );

        Button loginButton = createButton("LOGIN", NAVY);

        Label registerLink = createLink(
                "Belum memiliki akun? Daftar di sini"
        );

        loginButton.setOnAction(event -> {

            String email = emailField.getText().trim();
            String password = passwordField.getText();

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

        rightPanel.getChildren().addAll(
                welcome,
                subtitle,
                spacer,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                loginButton,
                registerLink,
                bottomSpacer,
                footer
        );

        showPage(leftPanel, rightPanel, "ADUIN - Login", 900, 550);
    }

    // ================= REGISTER PAGE =================

    private void showRegisterPage() {

        VBox leftPanel = createBrandPanel();

        VBox rightPanel = new VBox(10);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(25, 65, 25, 65));
        rightPanel.setPrefWidth(550);
        rightPanel.setStyle("-fx-background-color: white;");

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
                900,
                650
        );
    }

    // ================= BRAND PANEL =================

    private VBox createBrandPanel() {

        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(50));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: " + NAVY + ";");

        Label logo = new Label("ADUIN");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 38));
        logo.setTextFill(Color.WHITE);

        Label tagline = new Label("Aduan & Informasi");
        tagline.setFont(Font.font("Arial", 20));
        tagline.setTextFill(Color.WHITE);

        Label description = new Label(
                "Sampaikan aspirasi dan pengaduanmu.\n"
                + "Pantau setiap proses tindak lanjut\n"
                + "secara transparan dalam satu platform."
        );

        description.setFont(Font.font("Arial", 14));
        description.setTextFill(Color.web("#DCE8F5"));
        description.setLineSpacing(8);

        Label accent = new Label(
                "TRANSPARAN • RESPONSIF • TERPERCAYA"
        );
        accent.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        accent.setTextFill(Color.web("#69D3C5"));

        panel.getChildren().addAll(
                logo,
                tagline,
                description,
                accent
        );

        return panel;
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
                "-fx-background-color: " + color + ";"
                + "-fx-background-radius: 7;"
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
        footer.setFont(Font.font("Arial", 11));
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
            VBox leftPanel,
            VBox rightPanel,
            String title,
            int width,
            int height
    ) {

        HBox root = new HBox(leftPanel, rightPanel);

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
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
