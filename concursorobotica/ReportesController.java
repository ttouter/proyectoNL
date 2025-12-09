package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import com.example.concursorobotica.util.PDFExporter;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReportesController {

    // ===== REFERENCIAS FXML =====

    // TabPane y TableViews
    @FXML private TabPane tabPane;
    @FXML private TableView<Top3Data> tablaTopTres;
    @FXML private TableView<EquipoData> tablaEquiposCategoria;
    @FXML private TableView<EstadisticaData> tablaEstadisticas;

    // ComboBoxes
    @FXML private ComboBox<String> comboEventoTab1;
    @FXML private ComboBox<String> comboEventoTab2;
    @FXML private ComboBox<String> comboCategoriaTab2;

    // Labels del resumen
    @FXML private Label totalEquiposLabel;
    @FXML private Label totalParticipantesLabel;
    @FXML private Label equiposEvaluadosLabel;
    @FXML private Label eventosActivosLabel;

    // ===== COLUMNAS DE TABLA TOP 3 =====
    @FXML private TableColumn<Top3Data, Integer> colPos;
    @FXML private TableColumn<Top3Data, String> colEvento;
    @FXML private TableColumn<Top3Data, String> colCategoria;
    @FXML private TableColumn<Top3Data, String> colEquipo;
    @FXML private TableColumn<Top3Data, String> colProyecto;
    @FXML private TableColumn<Top3Data, Integer> colPuntuacion;
    @FXML private TableColumn<Top3Data, String> colCoach;

    // ===== COLUMNAS DE TABLA EQUIPOS =====
    @FXML private TableColumn<EquipoData, String> colCatCategoria;
    @FXML private TableColumn<EquipoData, String> colCatEvento;
    @FXML private TableColumn<EquipoData, String> colCatEquipo;
    @FXML private TableColumn<EquipoData, String> colCatProyecto;
    @FXML private TableColumn<EquipoData, String> colCatEstado;
    @FXML private TableColumn<EquipoData, String> colCatCoach;
    @FXML private TableColumn<EquipoData, Integer> colCatIntegrantes;

    // ===== COLUMNAS DE TABLA ESTADÍSTICAS =====
    @FXML private TableColumn<EstadisticaData, String> colEstEvento;
    @FXML private TableColumn<EstadisticaData, String> colEstLugar;
    @FXML private TableColumn<EstadisticaData, String> colEstFecha;
    @FXML private TableColumn<EstadisticaData, Integer> colEstEquipos;
    @FXML private TableColumn<EstadisticaData, Integer> colEstParticipantes;
    @FXML private TableColumn<EstadisticaData, Integer> colEstEvaluados;
    @FXML private TableColumn<EstadisticaData, Integer> colEstPendientes;

    // StageManager para manejar navegación
    private StageManager stageManager;

    // ===== MÉTODOS DE NAVEGACIÓN =====

    @FXML
    private void handleVolverAlDashboard() {
        String tipoUsuario = SessionManager.getTipoUsuario();
        String fxmlFile = "";
        String titulo = "";

        switch (tipoUsuario) {
            case "ADMIN":
                fxmlFile = "admin-dashboard-view.fxml";
                titulo = "Concurso de Robótica - Panel de Administración";
                break;
            case "JUEZ":
                fxmlFile = "juez-dashboard-view.fxml";
                titulo = "Concurso de Robótica - Panel del Juez";
                break;
            case "COACH":
                fxmlFile = "coach-view.fxml";
                titulo = "Concurso de Robótica - Panel del Coach";
                break;
            default:
                fxmlFile = "login-view.fxml";
                titulo = "Concurso de Robótica - Sistema de Login";
        }

        stageManager.navegarA(fxmlFile, titulo);
    }

    @FXML
    public void initialize() {
        // Inicializar StageManager
        stageManager = StageManager.getInstance();

        // Configurar columnas
        configurarColumnasTop3();
        configurarColumnasEquipos();
        configurarColumnasEstadisticas();

        // Cargar datos al iniciar
        cargarComboBoxes();
        cargarDatosTop3();
        cargarDatosEquipos();
        cargarEstadisticas();
        cargarResumenEstadisticas();
    }

    @FXML
    private void handleActualizar() {
        try {
            cargarDatosTop3();
            cargarDatosEquipos();
            cargarEstadisticas();
            cargarResumenEstadisticas();

            ErrorHandler.mostrarInfo("Actualizado", "Datos actualizados correctamente.",
                    stageManager.getPrimaryStage());
        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudieron actualizar los datos: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        comboEventoTab1.getSelectionModel().clearSelection();
        comboEventoTab2.getSelectionModel().clearSelection();
        comboCategoriaTab2.getSelectionModel().clearSelection();

        ErrorHandler.mostrarInfo("Filtros", "Filtros limpiados. Mostrando todos los datos.",
                stageManager.getPrimaryStage());

        cargarDatosTop3();
        cargarDatosEquipos();
    }

    // ===== CONFIGURACIÓN DE COLUMNAS =====

    private void configurarColumnasTop3() {
        colPos.setCellValueFactory(cellData -> cellData.getValue().posicionProperty().asObject());
        colEvento.setCellValueFactory(cellData -> cellData.getValue().eventoProperty());
        colCategoria.setCellValueFactory(cellData -> cellData.getValue().categoriaProperty());
        colEquipo.setCellValueFactory(cellData -> cellData.getValue().equipoProperty());
        colProyecto.setCellValueFactory(cellData -> cellData.getValue().proyectoProperty());
        colPuntuacion.setCellValueFactory(cellData -> cellData.getValue().puntuacionProperty().asObject());
        colCoach.setCellValueFactory(cellData -> cellData.getValue().coachProperty());
    }

    private void configurarColumnasEquipos() {
        colCatCategoria.setCellValueFactory(cellData -> cellData.getValue().categoriaProperty());
        colCatEvento.setCellValueFactory(cellData -> cellData.getValue().eventoProperty());
        colCatEquipo.setCellValueFactory(cellData -> cellData.getValue().equipoProperty());
        colCatProyecto.setCellValueFactory(cellData -> cellData.getValue().proyectoProperty());
        colCatEstado.setCellValueFactory(cellData -> cellData.getValue().estadoProperty());
        colCatCoach.setCellValueFactory(cellData -> cellData.getValue().coachProperty());
        colCatIntegrantes.setCellValueFactory(cellData -> cellData.getValue().integrantesProperty().asObject());
    }

    private void configurarColumnasEstadisticas() {
        colEstEvento.setCellValueFactory(cellData -> cellData.getValue().eventoProperty());
        colEstLugar.setCellValueFactory(cellData -> cellData.getValue().lugarProperty());
        colEstFecha.setCellValueFactory(cellData -> cellData.getValue().fechaProperty());
        colEstEquipos.setCellValueFactory(cellData -> cellData.getValue().equiposProperty().asObject());
        colEstParticipantes.setCellValueFactory(cellData -> cellData.getValue().participantesProperty().asObject());
        colEstEvaluados.setCellValueFactory(cellData -> cellData.getValue().evaluadosProperty().asObject());
        colEstPendientes.setCellValueFactory(cellData -> cellData.getValue().pendientesProperty().asObject());
    }

    // ===== MÉTODOS PARA CARGAR DATOS =====

    private void cargarComboBoxes() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Eventos para Tab 1
            String sqlEventos = "SELECT DISTINCT nombre_evento FROM eventos WHERE activo = TRUE";
            PreparedStatement pstmt = conn.prepareStatement(sqlEventos);
            ResultSet rs = pstmt.executeQuery();

            ObservableList<String> eventos = FXCollections.observableArrayList();
            eventos.add("Todos los eventos");
            while (rs.next()) {
                eventos.add(rs.getString("nombre_evento"));
            }
            comboEventoTab1.setItems(eventos);
            comboEventoTab2.setItems(eventos);

            // Categorías para Tab 2
            String sqlCategorias = "SELECT DISTINCT nombre_categoria FROM categorias";
            pstmt = conn.prepareStatement(sqlCategorias);
            rs = pstmt.executeQuery();

            ObservableList<String> categorias = FXCollections.observableArrayList();
            categorias.add("Todas las categorías");
            while (rs.next()) {
                categorias.add(rs.getString("nombre_categoria"));
            }
            comboCategoriaTab2.setItems(categorias);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarDatosTop3() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM reporte_top_tres WHERE posicion <= 3";

            // Aplicar filtro de evento si está seleccionado
            String eventoSeleccionado = comboEventoTab1.getValue();
            if (eventoSeleccionado != null && !eventoSeleccionado.equals("Todos los eventos")) {
                sql += " AND nombre_evento = '" + eventoSeleccionado + "'";
            }

            sql += " ORDER BY posicion";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            ObservableList<Top3Data> datos = FXCollections.observableArrayList();
            while (rs.next()) {
                datos.add(new Top3Data(
                        rs.getInt("posicion"),
                        rs.getString("nombre_evento"),
                        rs.getString("nombre_categoria"),
                        rs.getString("nombre_equipo"),
                        rs.getString("nombre_proyecto"),
                        rs.getInt("puntuacion_total"),
                        rs.getString("nombre_coach")
                ));
            }

            // Asignar los datos a la tabla (las columnas ya están configuradas)
            tablaTopTres.setItems(datos);

        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudieron cargar los datos del Top 3: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    private void cargarDatosEquipos() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM reporte_equipos_categoria WHERE 1=1";

            // Aplicar filtros
            String eventoSeleccionado = comboEventoTab2.getValue();
            String categoriaSeleccionada = comboCategoriaTab2.getValue();

            if (eventoSeleccionado != null && !eventoSeleccionado.equals("Todos los eventos")) {
                sql += " AND nombre_evento = '" + eventoSeleccionado + "'";
            }

            if (categoriaSeleccionada != null && !categoriaSeleccionada.equals("Todas las categorías")) {
                sql += " AND nombre_categoria = '" + categoriaSeleccionada + "'";
            }

            sql += " ORDER BY nombre_categoria, nombre_equipo";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            ObservableList<EquipoData> datos = FXCollections.observableArrayList();
            while (rs.next()) {
                datos.add(new EquipoData(
                        rs.getString("nombre_categoria"),
                        rs.getString("nombre_evento"),
                        rs.getString("nombre_equipo"),
                        rs.getString("nombre_proyecto"),
                        rs.getString("estado_proyecto"),
                        rs.getString("nombre_coach"),
                        rs.getInt("total_integrantes"),
                        rs.getString("lista_integrantes")
                ));
            }

            // Asignar los datos a la tabla (las columnas ya están configuradas)
            tablaEquiposCategoria.setItems(datos);

        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudieron cargar los datos de equipos: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    private void cargarEstadisticas() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM reporte_estadisticas_eventos";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            ObservableList<EstadisticaData> datos = FXCollections.observableArrayList();
            while (rs.next()) {
                datos.add(new EstadisticaData(
                        rs.getString("nombre_evento"),
                        rs.getString("lugar"),
                        rs.getString("fecha_evento"),
                        rs.getInt("total_equipos"),
                        rs.getInt("total_participantes"),
                        rs.getInt("equipos_evaluados"),
                        rs.getInt("equipos_pendientes")
                ));
            }

            // Asignar los datos a la tabla (las columnas ya están configuradas)
            tablaEstadisticas.setItems(datos);

        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudieron cargar las estadísticas: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    private void cargarResumenEstadisticas() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Total equipos
            String sqlEquipos = "SELECT COUNT(*) as total FROM equipos WHERE activo = TRUE";
            PreparedStatement pstmt = conn.prepareStatement(sqlEquipos);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                totalEquiposLabel.setText(String.valueOf(rs.getInt("total")));
            }

            // Total participantes
            String sqlParticipantes = "SELECT COUNT(*) as total FROM integrantes i JOIN equipos e ON i.id_equipo = e.id_equipo WHERE e.activo = TRUE";
            pstmt = conn.prepareStatement(sqlParticipantes);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                totalParticipantesLabel.setText(String.valueOf(rs.getInt("total")));
            }

            // Equipos evaluados
            String sqlEvaluados = "SELECT COUNT(*) as total FROM equipos WHERE estado_proyecto = 'EVALUADO' AND activo = TRUE";
            pstmt = conn.prepareStatement(sqlEvaluados);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                equiposEvaluadosLabel.setText(String.valueOf(rs.getInt("total")));
            }

            // Eventos activos
            String sqlEventos = "SELECT COUNT(*) as total FROM eventos WHERE activo = TRUE";
            pstmt = conn.prepareStatement(sqlEventos);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                eventosActivosLabel.setText(String.valueOf(rs.getInt("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== MÉTODOS PARA PDF =====

    @FXML
    private void handleExportarPDF() {
        try {
            Stage currentStage = stageManager.getPrimaryStage();

            if (currentStage == null) {
                ErrorHandler.mostrarError("Error", "No se pudo obtener la ventana actual",
                        stageManager.getPrimaryStage());
                return;
            }

            int selectedTab = tabPane.getSelectionModel().getSelectedIndex();

            switch (selectedTab) {
                case 0: // Tab Top 3
                    PDFExporter.exportarTop3PDF(currentStage);
                    ErrorHandler.mostrarExito("Éxito", "Reporte Top 3 exportado como PDF",
                            stageManager.getPrimaryStage());
                    break;

                case 1: // Tab Equipos
                    PDFExporter.exportarReporteEquiposCompleto(currentStage);
                    ErrorHandler.mostrarExito("Éxito", "Reporte de Equipos exportado como PDF",
                            stageManager.getPrimaryStage());
                    break;

                case 2: // Tab Estadísticas
                    PDFExporter.exportarReporteEquiposCompleto(currentStage);
                    ErrorHandler.mostrarExito("Éxito", "Reporte Estadístico exportado como PDF",
                            stageManager.getPrimaryStage());
                    break;

                default:
                    PDFExporter.exportarTop3PDF(currentStage);
                    ErrorHandler.mostrarExito("Éxito", "Reporte exportado como PDF",
                            stageManager.getPrimaryStage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudo exportar el PDF: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    // ===== CLASES DE DATOS =====

    public static class Top3Data {
        private final javafx.beans.property.SimpleIntegerProperty posicion;
        private final javafx.beans.property.SimpleStringProperty evento;
        private final javafx.beans.property.SimpleStringProperty categoria;
        private final javafx.beans.property.SimpleStringProperty equipo;
        private final javafx.beans.property.SimpleStringProperty proyecto;
        private final javafx.beans.property.SimpleIntegerProperty puntuacion;
        private final javafx.beans.property.SimpleStringProperty coach;

        public Top3Data(int posicion, String evento, String categoria, String equipo,
                        String proyecto, int puntuacion, String coach) {
            this.posicion = new javafx.beans.property.SimpleIntegerProperty(posicion);
            this.evento = new javafx.beans.property.SimpleStringProperty(evento);
            this.categoria = new javafx.beans.property.SimpleStringProperty(categoria);
            this.equipo = new javafx.beans.property.SimpleStringProperty(equipo);
            this.proyecto = new javafx.beans.property.SimpleStringProperty(proyecto);
            this.puntuacion = new javafx.beans.property.SimpleIntegerProperty(puntuacion);
            this.coach = new javafx.beans.property.SimpleStringProperty(coach);
        }

        // Getters properties para TableView
        public javafx.beans.property.IntegerProperty posicionProperty() { return posicion; }
        public int getPosicion() { return posicion.get(); }

        public javafx.beans.property.StringProperty eventoProperty() { return evento; }
        public String getEvento() { return evento.get(); }

        public javafx.beans.property.StringProperty categoriaProperty() { return categoria; }
        public String getCategoria() { return categoria.get(); }

        public javafx.beans.property.StringProperty equipoProperty() { return equipo; }
        public String getEquipo() { return equipo.get(); }

        public javafx.beans.property.StringProperty proyectoProperty() { return proyecto; }
        public String getProyecto() { return proyecto.get(); }

        public javafx.beans.property.IntegerProperty puntuacionProperty() { return puntuacion; }
        public int getPuntuacion() { return puntuacion.get(); }

        public javafx.beans.property.StringProperty coachProperty() { return coach; }
        public String getCoach() { return coach.get(); }
    }

    public static class EquipoData {
        private final javafx.beans.property.SimpleStringProperty categoria;
        private final javafx.beans.property.SimpleStringProperty evento;
        private final javafx.beans.property.SimpleStringProperty equipo;
        private final javafx.beans.property.SimpleStringProperty proyecto;
        private final javafx.beans.property.SimpleStringProperty estado;
        private final javafx.beans.property.SimpleStringProperty coach;
        private final javafx.beans.property.SimpleIntegerProperty integrantes;
        private final javafx.beans.property.SimpleStringProperty listaIntegrantes;

        public EquipoData(String categoria, String evento, String equipo, String proyecto,
                          String estado, String coach, int integrantes, String listaIntegrantes) {
            this.categoria = new javafx.beans.property.SimpleStringProperty(categoria);
            this.evento = new javafx.beans.property.SimpleStringProperty(evento);
            this.equipo = new javafx.beans.property.SimpleStringProperty(equipo);
            this.proyecto = new javafx.beans.property.SimpleStringProperty(proyecto);
            this.estado = new javafx.beans.property.SimpleStringProperty(estado);
            this.coach = new javafx.beans.property.SimpleStringProperty(coach);
            this.integrantes = new javafx.beans.property.SimpleIntegerProperty(integrantes);
            this.listaIntegrantes = new javafx.beans.property.SimpleStringProperty(listaIntegrantes);
        }

        public javafx.beans.property.StringProperty categoriaProperty() { return categoria; }
        public String getCategoria() { return categoria.get(); }

        public javafx.beans.property.StringProperty eventoProperty() { return evento; }
        public String getEvento() { return evento.get(); }

        public javafx.beans.property.StringProperty equipoProperty() { return equipo; }
        public String getEquipo() { return equipo.get(); }

        public javafx.beans.property.StringProperty proyectoProperty() { return proyecto; }
        public String getProyecto() { return proyecto.get(); }

        public javafx.beans.property.StringProperty estadoProperty() { return estado; }
        public String getEstado() { return estado.get(); }

        public javafx.beans.property.StringProperty coachProperty() { return coach; }
        public String getCoach() { return coach.get(); }

        public javafx.beans.property.IntegerProperty integrantesProperty() { return integrantes; }
        public int getIntegrantes() { return integrantes.get(); }

        public javafx.beans.property.StringProperty listaIntegrantesProperty() { return listaIntegrantes; }
        public String getListaIntegrantes() { return listaIntegrantes.get(); }
    }

    public static class EstadisticaData {
        private final javafx.beans.property.SimpleStringProperty evento;
        private final javafx.beans.property.SimpleStringProperty lugar;
        private final javafx.beans.property.SimpleStringProperty fecha;
        private final javafx.beans.property.SimpleIntegerProperty equipos;
        private final javafx.beans.property.SimpleIntegerProperty participantes;
        private final javafx.beans.property.SimpleIntegerProperty evaluados;
        private final javafx.beans.property.SimpleIntegerProperty pendientes;

        public EstadisticaData(String evento, String lugar, String fecha, int equipos,
                               int participantes, int evaluados, int pendientes) {
            this.evento = new javafx.beans.property.SimpleStringProperty(evento);
            this.lugar = new javafx.beans.property.SimpleStringProperty(lugar);
            this.fecha = new javafx.beans.property.SimpleStringProperty(fecha);
            this.equipos = new javafx.beans.property.SimpleIntegerProperty(equipos);
            this.participantes = new javafx.beans.property.SimpleIntegerProperty(participantes);
            this.evaluados = new javafx.beans.property.SimpleIntegerProperty(evaluados);
            this.pendientes = new javafx.beans.property.SimpleIntegerProperty(pendientes);
        }

        public javafx.beans.property.StringProperty eventoProperty() { return evento; }
        public String getEvento() { return evento.get(); }

        public javafx.beans.property.StringProperty lugarProperty() { return lugar; }
        public String getLugar() { return lugar.get(); }

        public javafx.beans.property.StringProperty fechaProperty() { return fecha; }
        public String getFecha() { return fecha.get(); }

        public javafx.beans.property.IntegerProperty equiposProperty() { return equipos; }
        public int getEquipos() { return equipos.get(); }

        public javafx.beans.property.IntegerProperty participantesProperty() { return participantes; }
        public int getParticipantes() { return participantes.get(); }

        public javafx.beans.property.IntegerProperty evaluadosProperty() { return evaluados; }
        public int getEvaluados() { return evaluados.get(); }

        public javafx.beans.property.IntegerProperty pendientesProperty() { return pendientes; }
        public int getPendientes() { return pendientes.get(); }
    }
}