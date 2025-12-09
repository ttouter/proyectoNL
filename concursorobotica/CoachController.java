package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.ResultSet;
import java.sql.CallableStatement;
import java.sql.Types;

public class CoachController {

    @FXML private ComboBox<String> eventoComboBox;
    @FXML private ComboBox<String> categoriaComboBox;
    @FXML private TextField nombreEquipoField;
    @FXML private TextField nombreProyectoField;
    @FXML private TextArea descripcionProyectoArea;
    @FXML private TextField nombreIntegranteField;
    @FXML private TextField edadIntegranteField;
    @FXML private TextField escuelaIntegranteField;
    @FXML private TextField gradoIntegranteField;
    @FXML private Label mensajeLabel;
    @FXML private Label contadorIntegrantesLabel;
    @FXML private ListView<String> integrantesListView;
    @FXML private Button btnVolverInicio;

    private ObservableList<String> integrantesData = FXCollections.observableArrayList();
    private int equipoActualId = 0;
    private int integrantesRegistrados = 0;
    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        configurarComboboxes();
        integrantesListView.setItems(integrantesData);
        cargarEventosDesdeBD();
        aplicarEstilos();
        actualizarContadorIntegrantes();
    }

    private void configurarComboboxes() {
        categoriaComboBox.getItems().addAll(
                "PRIMARIA", "SECUNDARIA", "PREPARATORIA", "UNIVERSIDAD"
        );
        categoriaComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                mostrarInfoEdadCategoria(newVal);
            }
        });
    }

    private void cargarEventosDesdeBD() {
        try {
            eventoComboBox.getItems().clear();
            String sql = "SELECT id_evento, nombre_evento FROM eventos WHERE activo = true";
            ResultSet rs = DatabaseConnection.executeQuery(sql);

            while (rs.next()) {
                eventoComboBox.getItems().add(rs.getString("nombre_evento"));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar eventos: " + e.getMessage());
        }
    }

    private void aplicarEstilos() {
        String estiloComun = "-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #52C5CB; -fx-border-width: 1.5; -fx-padding: 8; -fx-font-size: 14;";
        eventoComboBox.setStyle(estiloComun);
        categoriaComboBox.setStyle(estiloComun);
        nombreEquipoField.setStyle(estiloComun);
        nombreProyectoField.setStyle(estiloComun);
        descripcionProyectoArea.setStyle(estiloComun + "-fx-pref-height: 80;");
        nombreIntegranteField.setStyle(estiloComun);
        edadIntegranteField.setStyle(estiloComun);
        escuelaIntegranteField.setStyle(estiloComun);
        gradoIntegranteField.setStyle(estiloComun);

        contadorIntegrantesLabel.setStyle("-fx-text-fill: #5289CB; -fx-font-weight: bold; -fx-font-size: 14; " +
                "-fx-background-color: #ecf0f1; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");
    }

    @FXML
    private void handleRegistrarEquipo() {
        String nombreEquipo = nombreEquipoField.getText().trim();
        String nombreProyecto = nombreProyectoField.getText().trim();
        String descripcionProyecto = descripcionProyectoArea.getText().trim();
        String categoria = categoriaComboBox.getValue();
        String evento = eventoComboBox.getValue();

        if (nombreEquipo.isEmpty() || nombreProyecto.isEmpty() || categoria == null || evento == null) {
            mostrarMensaje("Error: Complete todos los campos (equipo, proyecto, categoría y evento)", true);
            return;
        }

        try {
            int idEvento = obtenerIdDesdeNombre("eventos", "nombre_evento", evento);
            int idCategoria = obtenerIdDesdeNombre("categorias", "nombre_categoria", categoria);
            int idCoach = SessionManager.getIdUsuario();

            String call = "{CALL RegistrarEquipo(?, ?, ?, ?, ?, ?, ?, ?)}";

            try (var conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall(call)) {

                cstmt.setString(1, nombreEquipo);
                cstmt.setString(2, nombreProyecto);
                cstmt.setString(3, descripcionProyecto.isEmpty() ? null : descripcionProyecto);
                cstmt.setInt(4, idEvento);
                cstmt.setInt(5, idCategoria);
                cstmt.setInt(6, idCoach);
                cstmt.registerOutParameter(7, Types.VARCHAR);
                cstmt.registerOutParameter(8, Types.INTEGER);

                cstmt.execute();

                String resultado = cstmt.getString(7);
                int equipoId = cstmt.getInt(8);

                if (resultado.startsWith("ERROR")) {
                    mostrarMensaje(resultado, true);
                } else {
                    equipoActualId = equipoId;
                    mostrarMensaje(resultado, false);

                    nombreEquipoField.setDisable(true);
                    nombreProyectoField.setDisable(true);
                    descripcionProyectoArea.setDisable(true);
                    eventoComboBox.setDisable(true);
                    categoriaComboBox.setDisable(true);

                    System.out.println("✅ Equipo registrado - ID: " + equipoActualId + ", Proyecto: " + nombreProyecto);
                }
            }

        } catch (Exception e) {
            mostrarMensaje("Error: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAgregarIntegrante() {
        if (equipoActualId == 0) {
            mostrarMensaje("Error: Primero debe registrar un equipo", true);
            return;
        }

        String nombre = nombreIntegranteField.getText().trim();
        String edadTexto = edadIntegranteField.getText().trim();
        String escuela = escuelaIntegranteField.getText().trim();
        String grado = gradoIntegranteField.getText().trim();

        if (nombre.isEmpty() || edadTexto.isEmpty()) {
            mostrarMensaje("Error: Complete nombre y edad del integrante", true);
            return;
        }

        try {
            int edad = Integer.parseInt(edadTexto);

            if (!validarEdadIntegrante(edad)) {
                mostrarMensaje("Error: Edad no válida para la categoría seleccionada", true);
                return;
            }

            String call = "{CALL AgregarIntegrante(?, ?, ?, ?, ?, ?)}";

            try (var conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall(call)) {

                cstmt.setInt(1, equipoActualId);
                cstmt.setString(2, nombre);
                cstmt.setInt(3, edad);
                cstmt.setString(4, escuela.isEmpty() ? null : escuela);
                cstmt.setString(5, grado.isEmpty() ? null : grado);
                cstmt.registerOutParameter(6, Types.VARCHAR);

                cstmt.execute();
                String resultado = cstmt.getString(6);

                if (resultado.startsWith("ERROR")) {
                    mostrarMensaje(resultado, true);
                } else {
                    integrantesRegistrados++;
                    actualizarContadorIntegrantes();

                    String integranteInfo = nombre + " - " + edad + " años" +
                            (escuela.isEmpty() ? "" : " - " + escuela);
                    integrantesData.add(integranteInfo);

                    nombreIntegranteField.clear();
                    edadIntegranteField.clear();
                    escuelaIntegranteField.clear();
                    gradoIntegranteField.clear();

                    mostrarMensaje(resultado, false);
                    System.out.println("✅ Integrante agregado - Total: " + integrantesRegistrados);

                    if (integrantesRegistrados == 3) {
                        mostrarMensaje("¡Perfecto! Ya tienes 3 integrantes. Puedes finalizar el registro.", false);
                    }
                }
            }

        } catch (NumberFormatException e) {
            mostrarMensaje("Error: La edad debe ser un número válido", true);
        } catch (Exception e) {
            mostrarMensaje("Error: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFinalizarRegistro() {
        if (equipoActualId == 0) {
            mostrarMensaje("Error: Primero debe registrar un equipo", true);
            return;
        }

        if (integrantesRegistrados != 3) {
            mostrarMensaje("Error: Debe tener EXACTAMENTE 3 integrantes. Actual: " + integrantesRegistrados, true);
            return;
        }

        if (nombreProyectoField.getText().trim().isEmpty()) {
            mostrarMensaje("Error: Debe ingresar un nombre para el proyecto", true);
            return;
        }

        try {
            String call = "{CALL FinalizarEquipo(?, ?)}";

            try (var conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall(call)) {

                cstmt.setInt(1, equipoActualId);
                cstmt.registerOutParameter(2, Types.VARCHAR);

                cstmt.execute();
                String resultado = cstmt.getString(2);

                if (resultado.startsWith("ERROR")) {
                    mostrarMensaje(resultado, true);
                } else {
                    mostrarMensaje(resultado, false);
                    System.out.println("✅ Equipo finalizado - ID: " + equipoActualId);

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Registro Completado");
                    alert.setHeaderText("¡Equipo registrado exitosamente!");
                    alert.setContentText("Equipo: " + nombreEquipoField.getText() + "\n" +
                            "Proyecto: " + nombreProyectoField.getText() + "\n" +
                            "Evento: " + eventoComboBox.getValue() + "\n" +
                            "Categoría: " + categoriaComboBox.getValue() + "\n" +
                            "Integrantes: " + integrantesRegistrados + "\n\n" +
                            "El equipo está listo para evaluación.");

                    alert.initOwner(stageManager.getPrimaryStage());
                    alert.showAndWait();

                    limpiarFormulario();
                }
            }

        } catch (Exception e) {
            mostrarMensaje("Error: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNuevoRegistro() {
        if (equipoActualId != 0 && integrantesRegistrados > 0) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Nuevo Registro");
            alert.setHeaderText("¿Está seguro?");
            alert.setContentText("Perderá el progreso del registro actual");

            alert.initOwner(stageManager.getPrimaryStage());

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                limpiarFormulario();
            }
        } else {
            limpiarFormulario();
        }
    }

    @FXML
    private void handleVolverInicio() {
        try {
            SessionManager.cerrarSesion();
            stageManager.navegarA("login-view.fxml", "Concurso de Robótica - Sistema de Login");
        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error de navegación",
                    "No se pudo regresar al inicio: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    private int obtenerIdDesdeNombre(String tabla, String campo, String valor) {
        try {
            String idField = tabla.equals("eventos") ? "id_evento" : "id_categoria";
            String sql = String.format("SELECT %s FROM %s WHERE %s = ?", idField, tabla, campo);
            ResultSet rs = DatabaseConnection.executeQuery(sql, valor);
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean validarEdadIntegrante(int edad) {
        try {
            String categoria = categoriaComboBox.getValue();
            if (categoria == null) return false;

            String sql = "SELECT edad_minima, edad_maxima FROM categorias WHERE nombre_categoria = ?";
            ResultSet rs = DatabaseConnection.executeQuery(sql, categoria);

            if (rs.next()) {
                int min = rs.getInt("edad_minima");
                int max = rs.getInt("edad_maxima");
                return edad >= min && edad <= max;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private void mostrarInfoEdadCategoria(String categoria) {
        try {
            String sql = "SELECT edad_minima, edad_maxima FROM categorias WHERE nombre_categoria = ?";
            ResultSet rs = DatabaseConnection.executeQuery(sql, categoria);

            if (rs.next()) {
                int min = rs.getInt("edad_minima");
                int max = rs.getInt("edad_maxima");
                mostrarMensaje("Edad válida: " + min + " a " + max + " años", false);
            }
        } catch (Exception e) {
            System.err.println("Error al obtener rango de edad: " + e.getMessage());
        }
    }

    private void actualizarContadorIntegrantes() {
        if (contadorIntegrantesLabel != null) {
            contadorIntegrantesLabel.setText(integrantesRegistrados + "/3");

            if (integrantesRegistrados == 0) {
                contadorIntegrantesLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 14; " +
                        "-fx-background-color: #ecf0f1; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");
            } else if (integrantesRegistrados < 3) {
                contadorIntegrantesLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 14; " +
                        "-fx-background-color: #ecf0f1; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");
            } else {
                contadorIntegrantesLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 14; " +
                        "-fx-background-color: #ecf0f1; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");
            }
        }
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        mensajeLabel.setText(mensaje);
        if (esError) {
            mensajeLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 13;");
        } else {
            mensajeLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 13;");
        }
    }

    private void limpiarFormulario() {
        equipoActualId = 0;
        integrantesRegistrados = 0;
        actualizarContadorIntegrantes();

        nombreEquipoField.clear();
        nombreEquipoField.setDisable(false);

        nombreProyectoField.clear();
        nombreProyectoField.setDisable(false);

        descripcionProyectoArea.clear();
        descripcionProyectoArea.setDisable(false);

        eventoComboBox.setValue(null);
        eventoComboBox.setDisable(false);
        categoriaComboBox.setValue(null);
        categoriaComboBox.setDisable(false);

        integrantesData.clear();
        nombreIntegranteField.clear();
        edadIntegranteField.clear();
        escuelaIntegranteField.clear();
        gradoIntegranteField.clear();
        mensajeLabel.setText("");
    }
}