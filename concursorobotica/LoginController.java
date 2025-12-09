package com.example.concursorobotica;

import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.*;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> profileComboBox;
    @FXML private Label mensajeLabel;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        profileComboBox.getItems().addAll("Administrador", "Juez", "Coach");
        profileComboBox.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #52C5CB; -fx-border-width: 1.5; -fx-padding: 8; -fx-font-size: 14;");

        ocultarMensaje();
    }

    @FXML
    private void handleLoginAction() {
        String usuarioInput = usernameField.getText().trim();
        String contrasena = passwordField.getText();
        String perfil = profileComboBox.getValue();

        if (usuarioInput.isEmpty() || contrasena.isEmpty() || perfil == null) {
            mostrarMensaje("Por favor complete todos los campos", true);
            return;
        }

        try {
            if (validarCredencialesBD(usuarioInput, contrasena, perfil)) {
                mostrarMensaje("✓ Inicio de sesión exitoso", false);
                redirectToDashboard();
            } else {
                mostrarMensaje("Credenciales incorrectas o usuario inactivo", true);
            }
        } catch (Exception e) {
            mostrarMensaje("Error de conexión con la base de datos. Verifique que el servidor esté en ejecución.", true);
        }
    }

    private boolean validarCredencialesBD(String usuarioInput, String contrasena, String perfil) {
        String tipoUsuarioBD = convertirPerfilABD(perfil);

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3307/concurso_robotica",
                    "app_robotica",
                    "AppRobotica2025!"
            );

            String sql = "SELECT id_usuario, password_hash, nombres, apellidos, tipo_usuario, email, activo " +
                    "FROM usuarios WHERE email = ? AND tipo_usuario = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, usuarioInput);
            pstmt.setString(2, tipoUsuarioBD);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                boolean activo = rs.getBoolean("activo");
                if (!activo) return false;

                String passwordHash = rs.getString("password_hash");
                boolean passwordCorrecta = PasswordUtils.verifyPassword(contrasena, passwordHash);

                if (passwordCorrecta) {
                    SessionManager.setIdUsuario(rs.getInt("id_usuario"));
                    SessionManager.setUsuarioActual(
                            rs.getString("nombres") + " " + rs.getString("apellidos"),
                            rs.getString("email"),
                            rs.getString("tipo_usuario")
                    );
                    return true;
                }
            }

        } catch (Exception e) {
            return false;

        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException ignored) {}
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }

        return false;
    }

    private String convertirPerfilABD(String perfil) {
        if (perfil == null) return "";
        return switch (perfil.toLowerCase()) {
            case "administrador" -> "ADMIN";
            case "juez" -> "JUEZ";
            case "coach" -> "COACH";
            default -> "";
        };
    }

    private void redirectToDashboard() {
        String fxmlFile;
        String titulo;

        try {
            String tipoUsuario = SessionManager.getTipoUsuario();
            switch (tipoUsuario) {
                case "ADMIN" -> { fxmlFile = "admin-dashboard-view.fxml"; titulo = "Panel de Administración"; }
                case "COACH" -> { fxmlFile = "coach-view.fxml"; titulo = "Panel de Coach"; }
                case "JUEZ" -> { fxmlFile = "juez-dashboard-view.fxml"; titulo = "Panel de Juez"; }
                default -> { fxmlFile = "login-view.fxml"; titulo = "Login"; }
            }
        } catch (Exception e) {
            fxmlFile = "coach-view.fxml";
            titulo = "Panel de Coach";
        }

        stageManager.navegarA(fxmlFile, "Concurso de Robótica - " + titulo);
    }

    @FXML
    private void handleIrARegistro() {
        stageManager.navegarA("register-view.fxml", "Concurso de Robótica - Registro de Usuario");
    }

    @FXML
    private void handleHelpAction() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda del Sistema");
        alert.setHeaderText("Soporte Técnico");
        alert.setContentText("""
                Para soporte técnico contacte:

                Email: soporte@concursorobotica.com
                Teléfono: +52 55 1234 5678

                • Las credenciales son personales e intransferibles
                • No comparta sus datos de acceso con nadie
                • Cambie su contraseña periódicamente
                • Cierre sesión al terminar""");
        alert.initOwner(stageManager.getPrimaryStage());
        alert.showAndWait();
    }

    @FXML
    private void handleLimpiarCampos() {
        usernameField.clear();
        passwordField.clear();
        profileComboBox.setValue(null);
        ocultarMensaje();
    }

    @FXML
    private void handleEnterKey() {
        handleLoginAction();
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        if (mensajeLabel != null) {
            mensajeLabel.setText(mensaje);
            mensajeLabel.setStyle(esError ?
                    "-fx-text-fill: #d32f2f; -fx-font-weight: bold; -fx-font-size: 13;" +
                            "-fx-background-color: #ffebee; -fx-background-radius: 8;" +
                            "-fx-padding: 8 12; -fx-border-color: #ffcdd2; -fx-border-radius: 8; -fx-border-width: 1;"
                    :
                    "-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 13;" +
                            "-fx-background-color: #e8f5e9; -fx-background-radius: 8;" +
                            "-fx-padding: 8 12; -fx-border-color: #c8e6c9; -fx-border-radius: 8; -fx-border-width: 1;"
            );

            VBox mensajeContainer = (VBox) mensajeLabel.getParent();
            if (mensajeContainer != null) mensajeContainer.setVisible(true);
        }
    }

    private void ocultarMensaje() {
        if (mensajeLabel != null) {
            mensajeLabel.setText("");
            VBox mensajeContainer = (VBox) mensajeLabel.getParent();
            if (mensajeContainer != null) mensajeContainer.setVisible(false);
        }
    }
}
