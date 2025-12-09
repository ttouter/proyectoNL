package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class EvaluarProyectoController {

    @FXML private Label categoriaTitleLabel;
    @FXML private Label categoriaActualLabel;
    @FXML private ComboBox<String> proyectosComboBox;
    @FXML private VBox proyectoInfoBox;
    @FXML private VBox formularioEvaluacionBox;
    @FXML private Label nombreProyectoLabel;
    @FXML private Label descripcionLabel;
    @FXML private Label equipoDetalleLabel;
    @FXML private Label coachLabel;
    @FXML private Label puntuacionCalculadaLabel;
    @FXML private Label nivelLabel;

    // Checkboxes - DISEÑO
    @FXML private CheckBox checkRegistroFechas;
    @FXML private CheckBox checkJustificacionCambios;
    @FXML private CheckBox checkDiagramasImagenes;
    @FXML private CheckBox checkOrtografiaRedaccion;
    @FXML private CheckBox checkPresentacion;
    @FXML private CheckBox checkVideoAnimacion;
    @FXML private CheckBox checkDisenoInventor;
    @FXML private CheckBox checkAnalisisElementos;
    @FXML private CheckBox checkEnsamblePrototipo;
    @FXML private CheckBox checkModeloAcorde;
    @FXML private CheckBox checkSimulacionCalculos;
    @FXML private CheckBox checkRestriccionesMovimientos;

    // Checkboxes - PROGRAMACIÓN
    @FXML private CheckBox checkSoftwareRobotC;
    @FXML private CheckBox checkUsoFunciones;
    @FXML private CheckBox checkComplejidadPrograma;
    @FXML private CheckBox checkJustificacionSecuencias;
    @FXML private CheckBox checkConocimientoEstructuras;
    @FXML private CheckBox checkRutinasDepuracion;
    @FXML private CheckBox checkCodigoModular;
    @FXML private CheckBox checkDocumentacionAutonomo;
    @FXML private CheckBox checkVinculacionAcciones;
    @FXML private CheckBox checkUsoSensoresAutonomo;
    @FXML private CheckBox checkVinculoJoystick;
    @FXML private CheckBox checkEficienciaCalibracion;
    @FXML private CheckBox checkHabilidadManipulacion;
    @FXML private CheckBox checkRespuestaDispositivo;
    @FXML private CheckBox checkDocumentacionDriver;
    @FXML private CheckBox checkDemostracion15s;
    @FXML private CheckBox checkSinInconvenientes;
    @FXML private CheckBox checkCumpleObjetivoDriver;
    @FXML private CheckBox checkExplicacionAutonomo;

    // Checkboxes - CONSTRUCCIÓN
    @FXML private CheckBox checkPrototipoEstetico;
    @FXML private CheckBox checkEstructurasEstables;
    @FXML private CheckBox checkSistemasTransmision;
    @FXML private CheckBox checkUsoSensores;
    @FXML private CheckBox checkCableadoAdecuado;
    @FXML private CheckBox checkSistemaNeumatico;
    @FXML private CheckBox checkConocimientoAlcance;
    @FXML private CheckBox checkEstructuraVex;
    @FXML private CheckBox checkProcesadorCortex;
    @FXML private CheckBox checkCalculosEstructuras;
    @FXML private CheckBox checkRelacionVelocidades;
    @FXML private CheckBox checkTrenEngranes;
    @FXML private CheckBox checkCentroGravedad;
    @FXML private CheckBox checkSistemasTransmisionCalc;
    @FXML private CheckBox checkPotencia;
    @FXML private CheckBox checkTorque;
    @FXML private CheckBox checkVelocidad;

    private String categoriaActual;
    private Map<CheckBox, Integer> criteriosCheckboxes = new HashMap<>();
    private CheckBox[] todosLosCheckboxes;
    private int equipoActualId = 0;
    private int evaluacionActualId = 0;
    private int idCategoriaActual = 0;
    private StageManager stageManager;

    public void setCategoria(String categoria) {
        this.categoriaActual = categoria;
        this.idCategoriaActual = obtenerIdCategoria(categoria);

        // ✅ También guardar en SessionManager por si acaso
        SessionManager.setCategoriaEvaluacion(categoria);

        if (categoriaTitleLabel != null) {
            actualizarInterfazParaCategoria();
        }
    }

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        inicializarCheckboxesArray();
        configurarListenersCheckboxes();

        // ✅ NUEVO: Obtener categoría desde SessionManager si no está seteada
        String categoriaDesdeSession = SessionManager.getCategoriaEvaluacion();
        if (categoriaDesdeSession != null && !categoriaDesdeSession.isEmpty() &&
                (categoriaActual == null || categoriaActual.isEmpty())) {

            System.out.println("DEBUG: Categoría obtenida de SessionManager: " + categoriaDesdeSession);
            this.categoriaActual = categoriaDesdeSession;
            this.idCategoriaActual = obtenerIdCategoria(categoriaDesdeSession);
            SessionManager.limpiarCategoriaEvaluacion(); // Limpiar después de usar
        }

        if (categoriaActual != null && !categoriaActual.isEmpty()) {
            actualizarInterfazParaCategoria();
        } else {
            // Si no hay categoría, mostrar error y volver
            ErrorHandler.mostrarError("Error", "No se ha seleccionado ninguna categoría.",
                    stageManager.getPrimaryStage());
            handleCambiarCategoria(); // Volver a seleccionar categoría
        }
    }

    private void inicializarCheckboxesArray() {
        todosLosCheckboxes = new CheckBox[]{
                // Diseño
                checkRegistroFechas, checkJustificacionCambios, checkDiagramasImagenes,
                checkOrtografiaRedaccion, checkPresentacion, checkVideoAnimacion,
                checkDisenoInventor, checkAnalisisElementos, checkEnsamblePrototipo,
                checkModeloAcorde, checkSimulacionCalculos, checkRestriccionesMovimientos,

                // Programación
                checkSoftwareRobotC, checkUsoFunciones, checkComplejidadPrograma,
                checkJustificacionSecuencias, checkConocimientoEstructuras, checkRutinasDepuracion,
                checkCodigoModular, checkDocumentacionAutonomo, checkVinculacionAcciones,
                checkUsoSensoresAutonomo, checkVinculoJoystick, checkEficienciaCalibracion,
                checkHabilidadManipulacion, checkRespuestaDispositivo, checkDocumentacionDriver,
                checkDemostracion15s, checkSinInconvenientes, checkCumpleObjetivoDriver,
                checkExplicacionAutonomo,

                // Construcción
                checkPrototipoEstetico, checkEstructurasEstables, checkSistemasTransmision,
                checkUsoSensores, checkCableadoAdecuado, checkSistemaNeumatico,
                checkConocimientoAlcance, checkEstructuraVex, checkProcesadorCortex,
                checkCalculosEstructuras, checkRelacionVelocidades, checkTrenEngranes,
                checkCentroGravedad, checkSistemasTransmisionCalc, checkPotencia,
                checkTorque, checkVelocidad
        };
    }

    private void configurarListenersCheckboxes() {
        for (CheckBox checkBox : todosLosCheckboxes) {
            if (checkBox != null) {
                checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    calcularPuntuacion();
                });
            }
        }
    }

    private void actualizarInterfazParaCategoria() {
        if (categoriaActual != null && categoriaTitleLabel != null) {
            categoriaTitleLabel.setText("EVALUAR PROYECTO - " + categoriaActual);
            categoriaActualLabel.setText(categoriaActual);
            cargarProyectosPendientes();
            cargarCriteriosDesdeBD();
        }
    }

    private void cargarCriteriosDesdeBD() {
        try {
            criteriosCheckboxes.clear();
            String sql = "SELECT id_criterio, nombre_criterio FROM criterios_evaluacion WHERE id_categoria = ? AND activo = true";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, idCategoriaActual);
                ResultSet rs = pstmt.executeQuery();

                int index = 0;
                while (rs.next() && index < todosLosCheckboxes.length) {
                    if (todosLosCheckboxes[index] != null) {
                        criteriosCheckboxes.put(todosLosCheckboxes[index], rs.getInt("id_criterio"));
                        todosLosCheckboxes[index].setText(rs.getString("nombre_criterio"));
                        index++;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar criterios desde BD: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cargarProyectosPendientes() {
        try {
            proyectosComboBox.getItems().clear();

            int idJuez = SessionManager.getIdUsuario();

            String sql = "SELECT e.id_equipo, e.nombre_proyecto, e.nombre_equipo " +
                    "FROM equipos e " +
                    "WHERE e.id_categoria = ? " +
                    "AND e.estado_proyecto = 'PENDIENTE' " +
                    "AND e.nombre_proyecto IS NOT NULL " +
                    "AND e.nombre_proyecto != '' " +
                    "AND EXISTS (SELECT 1 FROM jueces_eventos je " +
                    "           WHERE je.id_evento = e.id_evento " +
                    "           AND je.id_categoria = e.id_categoria " +
                    "           AND je.id_juez = ?)";

            System.out.println("DEBUG: Cargando proyectos para juez ID " + idJuez + ", categoría ID " + idCategoriaActual);

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, idCategoriaActual);
                pstmt.setInt(2, idJuez);

                ResultSet rs = pstmt.executeQuery();

                int contador = 0;
                while (rs.next()) {
                    String proyectoInfo = rs.getString("nombre_proyecto") + " - " + rs.getString("nombre_equipo");
                    proyectosComboBox.getItems().add(proyectoInfo);
                    contador++;
                }

                System.out.println("DEBUG: Se encontraron " + contador + " proyectos");

                if (contador == 0) {
                    proyectosComboBox.getItems().add("No hay proyectos pendientes");
                    proyectosComboBox.setValue("No hay proyectos pendientes");
                }
            }

            proyectosComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && !newVal.equals("No hay proyectos pendientes")) {
                    mostrarInformacionProyecto(newVal);
                }
            });

        } catch (Exception e) {
            System.err.println("Error al cargar proyectos: " + e.getMessage());
            e.printStackTrace();
            proyectosComboBox.getItems().add("Error al cargar proyectos");
        }
    }

    private void mostrarInformacionProyecto(String proyectoInfo) {
        try {
            String[] partes = proyectoInfo.split(" - ");
            String nombreProyecto = partes[0];
            String nombreEquipo = partes[1];

            String sql = "SELECT e.id_equipo, e.descripcion_proyecto, e.nombre_equipo, " +
                    "u.nombres, u.apellidos " +
                    "FROM equipos e " +
                    "JOIN usuarios u ON e.id_coach = u.id_usuario " +
                    "WHERE e.nombre_proyecto = ? AND e.nombre_equipo = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, nombreProyecto);
                pstmt.setString(2, nombreEquipo);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    equipoActualId = rs.getInt("id_equipo");

                    proyectoInfoBox.setVisible(true);
                    formularioEvaluacionBox.setVisible(true);

                    nombreProyectoLabel.setText(nombreProyecto);
                    descripcionLabel.setText(rs.getString("descripcion_proyecto"));
                    equipoDetalleLabel.setText(nombreEquipo);
                    coachLabel.setText(rs.getString("nombres") + " " + rs.getString("apellidos"));

                    resetearFormulario();
                    verificarEvaluacionExistente();
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar información del proyecto: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void verificarEvaluacionExistente() {
        try {
            String sql = "SELECT id_evaluacion FROM evaluaciones WHERE id_equipo = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, equipoActualId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    evaluacionActualId = rs.getInt("id_evaluacion");
                    cargarDetallesEvaluacion();
                } else {
                    evaluacionActualId = 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al verificar evaluación existente: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cargarDetallesEvaluacion() {
        try {
            resetearFormulario();

            String sql = "SELECT de.id_criterio, de.cumplido " +
                    "FROM detalles_evaluacion de " +
                    "WHERE de.id_evaluacion = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, evaluacionActualId);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    int idCriterio = rs.getInt("id_criterio");
                    boolean cumplido = rs.getBoolean("cumplido");

                    for (Map.Entry<CheckBox, Integer> entry : criteriosCheckboxes.entrySet()) {
                        if (entry.getValue() == idCriterio) {
                            entry.getKey().setSelected(cumplido);
                            break;
                        }
                    }
                }
            }
            calcularPuntuacion();
        } catch (Exception e) {
            System.err.println("Error al cargar detalles de evaluación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void resetearFormulario() {
        for (CheckBox checkBox : todosLosCheckboxes) {
            if (checkBox != null) {
                checkBox.setSelected(false);
            }
        }
        calcularPuntuacion();
    }

    private void calcularPuntuacion() {
        int checkboxesSeleccionados = 0;
        int totalCheckboxes = 0;

        for (CheckBox checkBox : todosLosCheckboxes) {
            if (checkBox != null && checkBox.isVisible()) {
                totalCheckboxes++;
                if (checkBox.isSelected()) {
                    checkboxesSeleccionados++;
                }
            }
        }

        if (totalCheckboxes > 0) {
            double porcentaje = (double) checkboxesSeleccionados / totalCheckboxes * 100;
            int puntuacion = calcularPuntuacionSegunPorcentaje(porcentaje);

            if (puntuacionCalculadaLabel != null) {
                puntuacionCalculadaLabel.setText(puntuacion + "/10");
            }
            if (nivelLabel != null) {
                nivelLabel.setText(obtenerNivel(puntuacion));
            }
        }
    }

    private int calcularPuntuacionSegunPorcentaje(double porcentaje) {
        if (porcentaje >= 95) return 10;
        if (porcentaje >= 80) return 8;
        if (porcentaje >= 60) return 6;
        if (porcentaje >= 40) return 4;
        return 2;
    }

    private String obtenerNivel(int puntuacion) {
        switch (puntuacion) {
            case 10: return "Excelente";
            case 8: return "Muy Bueno";
            case 6: return "Bueno";
            case 4: return "Medio";
            case 2: return "Deficiente";
            default: return "Sin evaluar";
        }
    }

    @FXML
    private void handleGuardarEvaluacion() {
        if (proyectosComboBox.getValue() == null || proyectosComboBox.getValue().equals("No hay proyectos pendientes")) {
            ErrorHandler.mostrarError("Error", "Por favor selecciona un proyecto antes de guardar.",
                    stageManager.getPrimaryStage());
            return;
        }

        if (equipoActualId == 0) {
            ErrorHandler.mostrarError("Error", "No hay proyecto seleccionado.",
                    stageManager.getPrimaryStage());
            return;
        }

        try {
            // Verificar si ya existe evaluación
            if (evaluacionActualId == 0) {
                // Crear nueva evaluación
                int idJuez = SessionManager.getIdUsuario();
                String sqlInsert = "INSERT INTO evaluaciones (id_equipo, id_juez) VALUES (?, ?)";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {

                    pstmt.setInt(1, equipoActualId);
                    pstmt.setInt(2, idJuez);
                    int filas = pstmt.executeUpdate();

                    if (filas > 0) {
                        // Obtener ID de la evaluación creada
                        String sqlId = "SELECT id_evaluacion FROM evaluaciones WHERE id_equipo = ? AND id_juez = ?";
                        try (PreparedStatement pstmt2 = conn.prepareStatement(sqlId)) {
                            pstmt2.setInt(1, equipoActualId);
                            pstmt2.setInt(2, idJuez);
                            ResultSet rs = pstmt2.executeQuery();
                            if (rs.next()) {
                                evaluacionActualId = rs.getInt("id_evaluacion");
                            }
                        }
                    }
                }
            }

            if (evaluacionActualId == 0) {
                ErrorHandler.mostrarError("Error", "No se pudo crear la evaluación.",
                        stageManager.getPrimaryStage());
                return;
            }

            // Guardar detalles de la evaluación
            guardarDetallesEvaluacion();

            // Actualizar puntuación total y comentarios
            actualizarPuntuacionTotal();

            // Actualizar estado del proyecto
            actualizarEstadoProyecto();

            ErrorHandler.mostrarExito("Éxito", "Evaluación guardada correctamente.",
                    stageManager.getPrimaryStage());

            // Cargar siguiente proyecto
            handleSiguienteProyecto();

        } catch (Exception e) {
            ErrorHandler.mostrarError("Error", "No se pudo guardar la evaluación: " + e.getMessage(),
                    stageManager.getPrimaryStage());
            e.printStackTrace();
        }
    }

    private void guardarDetallesEvaluacion() throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Eliminar detalles existentes
            String sqlDelete = "DELETE FROM detalles_evaluacion WHERE id_evaluacion = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
                pstmt.setInt(1, evaluacionActualId);
                pstmt.executeUpdate();
            }

            // Insertar nuevos detalles
            String sqlInsert = "INSERT INTO detalles_evaluacion (id_evaluacion, id_criterio, cumplido) VALUES (?, ?, true)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                for (Map.Entry<CheckBox, Integer> entry : criteriosCheckboxes.entrySet()) {
                    if (entry.getKey().isSelected()) {
                        pstmt.setInt(1, evaluacionActualId);
                        pstmt.setInt(2, entry.getValue());
                        pstmt.addBatch();
                    }
                }
                pstmt.executeBatch();
            }
        }
    }

    private void actualizarPuntuacionTotal() throws Exception {
        String textoPuntuacion = puntuacionCalculadaLabel.getText().replace("/10", "").trim();
        int puntuacion = 0;
        try {
            puntuacion = Integer.parseInt(textoPuntuacion);
        } catch (NumberFormatException e) {
            puntuacion = 0;
        }

        String sqlUpdate = "UPDATE evaluaciones SET puntuacion_total = ? WHERE id_evaluacion = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
            pstmt.setInt(1, puntuacion);
            pstmt.setInt(2, evaluacionActualId);
            pstmt.executeUpdate();
        }
    }

    private void actualizarEstadoProyecto() throws Exception {
        String sqlUpdate = "UPDATE equipos SET estado_proyecto = 'EVALUADO' WHERE id_equipo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
            pstmt.setInt(1, equipoActualId);
            pstmt.executeUpdate();
        }
    }

    @FXML
    private void handleSiguienteProyecto() {
        if (proyectosComboBox != null && proyectosComboBox.getValue() != null &&
                !proyectosComboBox.getValue().equals("No hay proyectos pendientes")) {

            int currentIndex = proyectosComboBox.getItems().indexOf(proyectosComboBox.getValue());
            if (currentIndex < proyectosComboBox.getItems().size() - 1) {
                proyectosComboBox.setValue(proyectosComboBox.getItems().get(currentIndex + 1));
            } else {
                ErrorHandler.mostrarInfo("Información",
                        "¡Has evaluado todos los proyectos disponibles en esta categoría!",
                        stageManager.getPrimaryStage());
                resetearFormulario();
                proyectoInfoBox.setVisible(false);
                formularioEvaluacionBox.setVisible(false);
            }
        }
    }

    @FXML
    private void handleCambiarCategoria() {
        stageManager.navegarA("seleccionar-categoria-view.fxml",
                "Concurso de Robótica - Seleccionar Categoría");
    }

    @FXML
    private void handleVolverDashboard() {
        String tipoUsuario = SessionManager.getTipoUsuario();
        if (tipoUsuario != null && tipoUsuario.equals("JUEZ")) {
            stageManager.navegarA("juez-dashboard-view.fxml",
                    "Concurso de Robótica - Panel del Juez");
        } else {
            stageManager.navegarA("login-view.fxml",
                    "Concurso de Robótica - Sistema de Login");
        }
    }

    private int obtenerIdCategoria(String categoria) {
        switch (categoria) {
            case "PRIMARIA": return 1;
            case "SECUNDARIA": return 2;
            case "PREPARATORIA": return 3;
            case "UNIVERSIDAD": return 4;
            default: return 1;
        }
    }

    // Método auxiliar para mostrar alertas (mantenido por compatibilidad)
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        alert.initOwner(stageManager.getPrimaryStage());
        alert.showAndWait();
    }
}