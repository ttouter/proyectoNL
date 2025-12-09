package com.example.concursorobotica;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import java.sql.*;

public class RegisterController {

    @FXML private TextField nombresField;
    @FXML private TextField apellidosField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Label strengthLabel;
    @FXML private ProgressBar strengthProgress;
    @FXML private Button togglePasswordBtn;
    @FXML private CheckBox termsCheckbox;
    @FXML private TextField tipoUsuarioField;

    private Connection connection;

    private static final String DB_URL = "jdbc:mysql://localhost:3307/concurso_robotica";
    private static final String DB_USER = "app_robotica";
    private static final String DB_PASSWORD = "AppRobotica2025!";

    @FXML
    public void initialize() {
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());

        passwordField.textProperty().addListener((o, oldV, newV) -> evaluarFuerzaPassword(newV));
        passwordVisibleField.textProperty().addListener((o, oldV, newV) -> evaluarFuerzaPassword(newV));

        configurarEstilosValidacion();
        inicializarConexionBD();
    }

    private void inicializarConexionBD() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (Exception ignored) {}
    }

    private void configurarEstilosValidacion() {
        TextField[] campos = {nombresField, apellidosField, emailField, tipoUsuarioField};

        for (TextField campo : campos) {
            campo.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    campo.setStyle("-fx-background-color: #ffffff; -fx-border-color: #52C5CB; -fx-border-radius: 6; -fx-border-width: 2;");
                } else {
                    campo.setStyle(campo.getText().isEmpty() ?
                            "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0;" :
                            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e0;");
                }
            });
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        boolean mostrar = !passwordVisibleField.isVisible();

        passwordVisibleField.setVisible(mostrar);
        passwordVisibleField.setManaged(mostrar);

        passwordField.setVisible(!mostrar);
        passwordField.setManaged(!mostrar);

        togglePasswordBtn.setText(mostrar ? "OCULTAR" : "MOSTRAR");
    }

    private void evaluarFuerzaPassword(String password) {
        if (password == null || password.isEmpty()) {
            strengthProgress.setProgress(0);
            strengthLabel.setText("Muy débil");
            strengthLabel.setStyle("-fx-text-fill: #e53e3e;");
            return;
        }

        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) score++;

        strengthProgress.setProgress(score / 5.0);

        switch (score) {
            case 0, 1 -> {
                strengthLabel.setText("Muy débil");
                strengthLabel.setStyle("-fx-text-fill: #e53e3e;");
            }
            case 2 -> {
                strengthLabel.setText("Débil");
                strengthLabel.setStyle("-fx-text-fill: #ed8936;");
            }
            case 3 -> {
                strengthLabel.setText("Media");
                strengthLabel.setStyle("-fx-text-fill: #ecc94b;");
            }
            case 4 -> {
                strengthLabel.setText("Buena");
                strengthLabel.setStyle("-fx-text-fill: #48bb78;");
            }
            case 5 -> {
                strengthLabel.setText("Excelente");
                strengthLabel.setStyle("-fx-text-fill: #38a169;");
            }
        }
    }

    @FXML
    private void mostrarTerminos() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Términos y Condiciones");
        alert.setHeaderText("CONCURSO NACIONAL DE ROBÓTICA 2025");
        alert.setContentText("""
            ARTÍCULO 1 - PARTICIPACIÓN
            • El concurso está abierto a estudiantes de instituciones educativas reconocidas.
            • Cada participante debe registrarse con información veraz y completa.
            
            ARTÍCULO 2 - REQUISITOS TÉCNICOS
            • Los robots deben cumplir con las especificaciones técnicas publicadas.
            • Todo equipo debe pasar inspección técnica antes de la competencia.
            
            ARTÍCULO 3 - PROPIEDAD INTELECTUAL
            • Los participantes conservan los derechos de sus diseños y código.
            • La organización puede utilizar fotografías y videos para fines promocionales.
            
            ARTÍCULO 4 - PREMIOS
            • Los premios serán otorgados según el fallo del jurado calificador.
            • Las decisiones del jurado son definitivas e inapelables.
            
            ARTÍCULO 5 - RESPONSABILIDAD
            • Los participantes son responsables de su equipo durante todo el evento.
            • La organización no se hace responsable por daños o pérdidas de equipos personales.
            
            ARTÍCULO 6 - PRIVACIDAD
            • Los datos personales serán utilizados exclusivamente para fines del concurso.
            • No se compartirá información con terceros sin consentimiento expreso.
            
            Para más información, contacte al comité organizador.
            """);
        alert.getDialogPane().setPrefSize(600, 500);
        alert.showAndWait();
    }

    @FXML
    private void registrarUsuario() {
        if (!validarCamposObligatorios()) return;

        if (!validarCorreo(emailField.getText())) {
            mostrarAlerta("Correo inválido", "Ingrese un correo válido.", AlertType.ERROR);
            return;
        }

        if (!termsCheckbox.isSelected()) {
            mostrarAlerta("Términos", "Debe aceptar los términos.", AlertType.WARNING);
            return;
        }

        if (correoExiste(emailField.getText())) {
            mostrarAlerta("Correo existente", "El correo ya está registrado.", AlertType.WARNING);
            return;
        }

        if (!registrarEnBaseDatos()) {
            mostrarAlerta("Error", "No se pudo registrar al usuario.", AlertType.ERROR);
            return;
        }

        mostrarAlerta("Registro exitoso", "La cuenta ha sido creada correctamente.", AlertType.INFORMATION);
        limpiarFormulario();
        SceneNavigator.cambiarEscena("login-view.fxml");
    }

    private boolean validarCamposObligatorios() {
        return !(nombresField.getText().isEmpty() ||
                apellidosField.getText().isEmpty() ||
                emailField.getText().isEmpty() ||
                passwordField.getText().isEmpty());
    }

    private boolean validarCorreo(String correo) {
        return correo.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private boolean correoExiste(String correo) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT email FROM usuarios WHERE email = ?"
            );
            stmt.setString(1, correo);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean registrarEnBaseDatos() {
        try {
            String sql = """
                    INSERT INTO usuarios (nombres, apellidos, email, password_hash, tipo_usuario, activo)
                    VALUES (?, ?, ?, ?, 'COACH', 1)
                    """;

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, nombresField.getText());
            stmt.setString(2, apellidosField.getText());
            stmt.setString(3, emailField.getText());
            stmt.setString(4, PasswordUtils.hashPassword(passwordField.getText()));

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            return false;
        }
    }

    private void limpiarFormulario() {
        nombresField.clear();
        apellidosField.clear();
        emailField.clear();
        passwordField.clear();
        passwordVisibleField.clear();
        termsCheckbox.setSelected(false);
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    @FXML
    private void irALogin() {
        SceneNavigator.cambiarEscena("login-view.fxml");
    }
}
