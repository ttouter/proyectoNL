package com.example.concursorobotica;

import com.example.concursorobotica.util.CoachDAO;
import com.example.concursorobotica.model.Coach;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.concursorobotica.util.StageManager;
import com.example.concursorobotica.model.Evento;
import com.example.concursorobotica.model.Juez;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class AdminController {

    @FXML
    private TableView<Coach> tablaCoaches;
    @FXML
    private TableColumn<Coach, String> colNombre;
    @FXML
    private TableColumn<Coach, String> colCorreo;
    @FXML
    private TableColumn<Coach, String> colCategoria;
    @FXML
    private Button btnConvertir;

    // Nuevos controles para admin-view.fxml
    @FXML
    private ComboBox<Evento> eventoComboBox;
    @FXML
    private TextField nombreEventoField;
    @FXML
    private DatePicker fechaEventoPicker;
    @FXML
    private TextField lugarEventoField;
    @FXML
    private ComboBox<Juez> juezComboBox;
    @FXML
    private ComboBox<String> categoriaComboBox;
    @FXML
    private ListView<String> juecesAsignadosListView;
    @FXML
    private Label mensajeLabel;
    @FXML
    private Button btnVolverDashboard;

    private CoachDAO coachDAO = new CoachDAO();
    private StageManager stageManager;

    // La categoría del admin (o equipo del admin) que NO debe coincidir
    private String categoriaAdmin;
    private Evento eventoSeleccionado;

    public void setCategoriaAdmin(String categoria) {
        this.categoriaAdmin = categoria;
        cargarCoaches();
    }

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        System.out.println("DEBUG: Inicializando AdminController...");

        // Primero verificar conexión
        verificarConexionBD();

        // Configurar tabla de coaches (si existe)
        if (colNombre != null) {
            colNombre.setCellValueFactory(c -> c.getValue().nombreProperty());
            colCorreo.setCellValueFactory(c -> c.getValue().correoProperty());
            colCategoria.setCellValueFactory(c -> c.getValue().categoriaProperty());
        }

        // Cargar datos para la vista de admin
        if (eventoComboBox != null) {
            System.out.println("DEBUG: Cargando componentes de gestión de eventos...");
            cargarEventosComboBox();
            cargarCategoriasComboBox();
            cargarJuecesDisponibles();

            // Añadir listener para cuando se seleccione un evento
            eventoComboBox.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) {
                            handleSeleccionarEvento();
                        }
                    }
            );
        }
    }

    // ========== MÉTODOS MEJORADOS PARA CARGA DE DATOS ==========

    private void verificarConexionBD() {
        System.out.println("=== VERIFICANDO CONEXIÓN BD ===");
        boolean conexionOk = DatabaseConnection.testConnection();
        System.out.println("Conexión a BD: " + (conexionOk ? "OK" : "FALLIDA"));

        if (!conexionOk) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Conexión");
            alert.setHeaderText("No se puede conectar a la base de datos");
            alert.setContentText("Verifica:\n1. Que MySQL esté corriendo\n2. Que el puerto 3307 sea correcto\n3. Que las credenciales sean válidas");
            alert.showAndWait();
        }
    }

    private void cargarEventosComboBox() {
        try {
            System.out.println("DEBUG: Intentando cargar eventos desde BD...");

            // Primero, verifiquemos si hay conexión
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null || conn.isClosed()) {
                System.err.println("ERROR: No hay conexión a la BD");
                mostrarMensaje("No hay conexión a la base de datos", "error");
                return;
            }

            ResultSet rs = DatabaseConnection.executeQuery(
                    "SELECT id_evento, nombre_evento, fecha_evento, lugar " +
                            "FROM eventos ORDER BY fecha_evento DESC"
            );

            if (rs == null) {
                System.err.println("ERROR: ResultSet es null - ¿Consulta falló?");
                mostrarMensaje("Error al obtener eventos de la base de datos", "error");
                return;
            }

            ObservableList<Evento> eventos = FXCollections.observableArrayList();
            int contador = 0;

            while (rs.next()) {
                contador++;
                int id = rs.getInt("id_evento");
                String nombre = rs.getString("nombre_evento");
                Date fechaSql = rs.getDate("fecha_evento");
                String lugar = rs.getString("lugar");

                // Convertir java.sql.Date a java.time.LocalDate
                LocalDate fecha = fechaSql != null ? fechaSql.toLocalDate() : null;

                System.out.println("DEBUG: Evento encontrado - ID: " + id +
                        ", Nombre: " + nombre +
                        ", Fecha: " + fecha +
                        ", Lugar: " + lugar);

                // Crear objeto Evento - Asegúrate de que tu clase Evento soporte estos parámetros
                Evento evento;
                try {
                    // Intenta usar constructor con más parámetros si existe
                    evento = new Evento(id, nombre, fecha, lugar);
                } catch (Exception e) {
                    // Si no existe, usa el constructor básico
                    evento = new Evento(id, nombre);
                    System.out.println("ADVERTENCIA: Usando constructor básico para Evento");
                }

                eventos.add(evento);
            }
            rs.close();

            System.out.println("DEBUG: Total eventos cargados: " + contador);

            if (eventos.isEmpty()) {
                System.out.println("INFO: No se encontraron eventos en la BD");
                mostrarMensaje("No hay eventos registrados. Puedes crear uno nuevo.", "info");
            } else {
                mostrarMensaje("Eventos cargados: " + contador, "success");
            }

            // Actualizar ComboBox
            eventoComboBox.setItems(eventos);

            // Seleccionar el primer evento si existe
            if (!eventos.isEmpty()) {
                eventoComboBox.getSelectionModel().selectFirst();
                eventoSeleccionado = eventoComboBox.getValue();
                if (eventoSeleccionado != null) {
                    System.out.println("DEBUG: Evento seleccionado automáticamente: " + eventoSeleccionado.getNombre());
                    cargarJuecesAsignados(eventoSeleccionado.getId());
                }
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL en cargarEventosComboBox: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error de base de datos al cargar eventos: " + e.getMessage(), "error");
        } catch (Exception e) {
            System.err.println("ERROR inesperado en cargarEventosComboBox: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error inesperado al cargar eventos", "error");
        }
    }

    private void cargarCategoriasComboBox() {
        try {
            System.out.println("DEBUG: Cargando categorías desde BD...");

            ResultSet rs = DatabaseConnection.executeQuery(
                    "SELECT id_categoria, nombre_categoria FROM categorias ORDER BY nombre_categoria"
            );

            if (rs == null) {
                System.err.println("ERROR: ResultSet null para categorías");
                // Usar valores por defecto
                cargarCategoriasPorDefecto();
                return;
            }

            ObservableList<String> categorias = FXCollections.observableArrayList();
            int contador = 0;

            while (rs.next()) {
                contador++;
                String nombreCategoria = rs.getString("nombre_categoria");
                System.out.println("DEBUG: Categoría " + contador + ": " + nombreCategoria);
                categorias.add(nombreCategoria);
            }
            rs.close();

            System.out.println("DEBUG: Total categorías cargadas: " + contador);

            if (categorias.isEmpty()) {
                System.out.println("ADVERTENCIA: No hay categorías en BD, usando valores por defecto");
                cargarCategoriasPorDefecto();
            } else {
                categoriaComboBox.setItems(categorias);
                // Seleccionar la primera categoría
                if (!categorias.isEmpty()) {
                    categoriaComboBox.getSelectionModel().selectFirst();
                }
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL al cargar categorías: " + e.getMessage());
            e.printStackTrace();
            cargarCategoriasPorDefecto();
        } catch (Exception e) {
            System.err.println("ERROR inesperado al cargar categorías: " + e.getMessage());
            e.printStackTrace();
            cargarCategoriasPorDefecto();
        }
    }

    private void cargarCategoriasPorDefecto() {
        ObservableList<String> categoriasDefault = FXCollections.observableArrayList(
                "Lego", "Vex", "Arduino", "General", "Avanzado", "Principiante"
        );
        categoriaComboBox.setItems(categoriasDefault);
        System.out.println("DEBUG: Usando categorías por defecto");
    }

    private void cargarJuecesDisponibles() {
        try {
            System.out.println("DEBUG: Cargando jueces disponibles...");

            // Primero probemos con diferentes columnas según tu estructura
            String[] posiblesColumnasNombre = {"nombres", "nombre", "nombres_usuario"};
            String[] posiblesColumnasApellido = {"apellidos", "apellido", "apellidos_usuario"};

            String query = "SELECT u.id_usuario, u.nombres, u.apellidos FROM usuarios u " +
                    "WHERE u.tipo_usuario = ? AND u.activo = true ORDER BY u.nombres";

            System.out.println("DEBUG: Query para jueces: " + query);

            ResultSet rs = DatabaseConnection.executeQuery(query, "JUEZ");

            if (rs == null) {
                System.err.println("ERROR: ResultSet null para jueces");
                mostrarMensaje("No se pudieron cargar los jueces disponibles", "error");
                return;
            }

            ObservableList<Juez> jueces = FXCollections.observableArrayList();
            int contador = 0;

            while (rs.next()) {
                contador++;
                int id = rs.getInt("id_usuario");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");

                System.out.println("DEBUG: Juez encontrado - ID: " + id +
                        ", Nombres: " + nombres + ", Apellidos: " + apellidos);

                String nombreCompleto = (nombres != null ? nombres : "") + " " +
                        (apellidos != null ? apellidos : "");
                nombreCompleto = nombreCompleto.trim();

                if (!nombreCompleto.isEmpty()) {
                    jueces.add(new Juez(id, nombreCompleto));
                }
            }
            rs.close();

            System.out.println("DEBUG: Total jueces cargados: " + contador);

            if (jueces.isEmpty()) {
                System.out.println("INFO: No hay jueces disponibles en el sistema");
                mostrarMensaje("No hay jueces disponibles. Primero debe asignar el rol JUEZ a usuarios.", "info");
            }

            juezComboBox.setItems(jueces);

        } catch (SQLException e) {
            System.err.println("ERROR SQL en cargarJuecesDisponibles: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error al cargar jueces: " + e.getMessage(), "error");
        } catch (Exception e) {
            System.err.println("ERROR inesperado en cargarJuecesDisponibles: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error inesperado al cargar jueces", "error");
        }
    }

    private void cargarJuecesAsignados(int eventoId) {
        try {
            System.out.println("DEBUG: Cargando jueces asignados para evento ID: " + eventoId);

            // Consulta mejorada para obtener jueces asignados
            String query = "SELECT je.id_evento, u.id_usuario, u.nombres, u.apellidos, " +
                    "c.id_categoria, c.nombre_categoria " +
                    "FROM jueces_eventos je " +
                    "INNER JOIN usuarios u ON je.id_juez = u.id_usuario " +
                    "INNER JOIN categorias c ON je.id_categoria = c.id_categoria " +
                    "WHERE je.id_evento = ? " +
                    "ORDER BY c.nombre_categoria, u.nombres";

            System.out.println("DEBUG: Ejecutando query: " + query + " con eventoId: " + eventoId);

            ResultSet rs = DatabaseConnection.executeQuery(query, eventoId);

            if (rs == null) {
                System.err.println("ERROR: ResultSet null para jueces asignados");
                if (juecesAsignadosListView != null) {
                    juecesAsignadosListView.getItems().clear();
                    juecesAsignadosListView.setPlaceholder(new Label("No hay jueces asignados"));
                }
                return;
            }

            ObservableList<String> juecesAsignados = FXCollections.observableArrayList();
            int contador = 0;

            while (rs.next()) {
                contador++;
                int juezId = rs.getInt("id_usuario");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String categoria = rs.getString("nombre_categoria");

                System.out.println("DEBUG: Juez asignado " + contador +
                        " - ID: " + juezId +
                        ", Nombre: " + nombres + " " + apellidos +
                        ", Categoría: " + categoria);

                if (nombres != null && apellidos != null && categoria != null) {
                    String item = String.format("ID: %d - %s %s - %s",
                            juezId, nombres, apellidos, categoria);
                    juecesAsignados.add(item);
                }
            }
            rs.close();

            System.out.println("DEBUG: Total jueces asignados encontrados: " + contador);

            if (juecesAsignadosListView != null) {
                juecesAsignadosListView.setItems(juecesAsignados);

                if (contador == 0) {
                    juecesAsignadosListView.setPlaceholder(new Label("No hay jueces asignados a este evento"));
                    mostrarMensaje("Este evento no tiene jueces asignados", "info");
                } else {
                    mostrarMensaje("Jueces asignados cargados: " + contador, "success");
                }
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL en cargarJuecesAsignados: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error al cargar jueces asignados: " + e.getMessage(), "error");
        } catch (Exception e) {
            System.err.println("ERROR inesperado en cargarJuecesAsignados: " + e.getMessage());
            e.printStackTrace();
            mostrarMensaje("Error inesperado al cargar jueces asignados", "error");
        }
    }

    // ========== MÉTODOS DE ACCIÓN (sin cambios) ==========

    @FXML
    private void handleSeleccionarEvento() {
        eventoSeleccionado = eventoComboBox.getValue();
        if (eventoSeleccionado != null) {
            System.out.println("DEBUG: Evento seleccionado manualmente: " + eventoSeleccionado.getNombre());
            mensajeLabel.setText("Evento seleccionado: " + eventoSeleccionado.getNombre());
            mensajeLabel.setStyle("-fx-text-fill: #27ae60;");

            // Cargar jueces asignados a este evento
            cargarJuecesAsignados(eventoSeleccionado.getId());
        }
    }

    @FXML
    private void handleEliminarEvento() {
        Evento evento = eventoComboBox.getValue();
        if (evento == null) {
            mostrarMensaje("Por favor seleccione un evento para eliminar", "error");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar el evento?");
        confirmacion.setContentText("Evento: " + evento.getNombre() + "\nEsta acción no se puede deshacer.");

        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            try {
                // Primero eliminar las asignaciones de jueces a este evento
                DatabaseConnection.executeUpdate(
                        "DELETE FROM jueces_eventos WHERE id_evento = ?",
                        evento.getId()
                );

                // Luego eliminar el evento
                int resultado = DatabaseConnection.executeUpdate(
                        "DELETE FROM eventos WHERE id_evento = ?",
                        evento.getId()
                );

                if (resultado > 0) {
                    mostrarMensaje("Evento eliminado correctamente", "success");
                    cargarEventosComboBox(); // Actualizar combo
                    if (juecesAsignadosListView != null) juecesAsignadosListView.getItems().clear(); // Limpiar lista
                } else {
                    mostrarMensaje("No se pudo eliminar el evento", "error");
                }
            } catch (Exception e) {
                mostrarMensaje("Error al eliminar evento: " + e.getMessage(), "error");
            }
        }
    }

    @FXML
    private void handleCrearEvento() {
        String nombre = nombreEventoField.getText().trim();
        LocalDate fecha = fechaEventoPicker.getValue();
        String lugar = lugarEventoField.getText().trim();

        if (nombre.isEmpty() || fecha == null || lugar.isEmpty()) {
            mostrarMensaje("Por favor complete todos los campos", "error");
            return;
        }

        try {
            int resultado = DatabaseConnection.executeUpdate(
                    "INSERT INTO eventos (nombre_evento, fecha_evento, lugar) VALUES (?, ?, ?)",
                    nombre, Date.valueOf(fecha), lugar
            );

            if (resultado > 0) {
                mostrarMensaje("Evento creado exitosamente", "success");

                // Limpiar campos
                nombreEventoField.clear();
                fechaEventoPicker.setValue(null);
                lugarEventoField.clear();

                // Actualizar combo
                cargarEventosComboBox();
            } else {
                mostrarMensaje("Error al crear evento", "error");
            }

        } catch (Exception e) {
            mostrarMensaje("Error al crear evento: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleAsignarJuez() {
        if (eventoSeleccionado == null) {
            mostrarMensaje("Primero seleccione un evento", "error");
            return;
        }

        Juez juez = juezComboBox.getValue();
        String categoriaSeleccionada = categoriaComboBox.getValue();

        if (juez == null || categoriaSeleccionada == null) {
            mostrarMensaje("Seleccione un juez y una categoría", "error");
            return;
        }

        try {
            // Obtener el id_categoria según el nombre seleccionado
            ResultSet rsCategoria = DatabaseConnection.executeQuery(
                    "SELECT id_categoria FROM categorias WHERE nombre_categoria = ?",
                    categoriaSeleccionada
            );

            if (rsCategoria == null || !rsCategoria.next()) {
                mostrarMensaje("Categoría no encontrada en la base de datos", "error");
                if (rsCategoria != null) rsCategoria.close();
                return;
            }

            int idCategoria = rsCategoria.getInt("id_categoria");
            rsCategoria.close();

            // Verificar máximo 3 jueces por categoría
            if (!verificarMaximoJueces(eventoSeleccionado.getId(), idCategoria)) {
                mostrarMensaje("Máximo 3 jueces por categoría alcanzado", "error");
                return;
            }

            // Asignar juez al evento
            int resultado = DatabaseConnection.executeUpdate(
                    "INSERT INTO jueces_eventos (id_evento, id_juez, id_categoria) VALUES (?, ?, ?)",
                    eventoSeleccionado.getId(), juez.getId(), idCategoria
            );

            if (resultado > 0) {
                mostrarMensaje("Juez asignado correctamente a la categoría: " + categoriaSeleccionada, "success");
                cargarJuecesAsignados(eventoSeleccionado.getId());
                // Recargar jueces disponibles para reflejar cambios
                cargarJuecesDisponibles();
            } else {
                mostrarMensaje("Error al asignar juez", "error");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Código de error para duplicado en MySQL
                mostrarMensaje("Este juez ya está asignado a esta categoría en el evento seleccionado", "error");
            } else {
                mostrarMensaje("Error al asignar juez: " + e.getMessage(), "error");
            }
        } catch (Exception e) {
            mostrarMensaje("Error al asignar juez: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleQuitarJuez() {
        String juezSeleccionado = juecesAsignadosListView.getSelectionModel().getSelectedItem();
        if (juezSeleccionado == null || eventoSeleccionado == null) {
            mostrarMensaje("Seleccione un juez de la lista", "error");
            return;
        }

        try {
            // Extraer ID del juez del string (formato: "ID: X - Nombre Apellido - Categoría")
            String[] partes = juezSeleccionado.split(" - ");
            if (partes.length < 3) {
                mostrarMensaje("Formato de juez inválido", "error");
                return;
            }

            int juezId = Integer.parseInt(partes[0].replace("ID: ", "").trim());
            String nombreCategoria = partes[2].trim();

            // Obtener id_categoria
            ResultSet rsCategoria = DatabaseConnection.executeQuery(
                    "SELECT id_categoria FROM categorias WHERE nombre_categoria = ?",
                    nombreCategoria
            );

            if (rsCategoria == null || !rsCategoria.next()) {
                mostrarMensaje("Categoría no encontrada", "error");
                if (rsCategoria != null) rsCategoria.close();
                return;
            }

            int idCategoria = rsCategoria.getInt("id_categoria");
            rsCategoria.close();

            // Eliminar asignación
            int resultado = DatabaseConnection.executeUpdate(
                    "DELETE FROM jueces_eventos WHERE id_evento = ? AND id_juez = ? AND id_categoria = ?",
                    eventoSeleccionado.getId(), juezId, idCategoria
            );

            if (resultado > 0) {
                mostrarMensaje("Juez removido del evento", "success");
                cargarJuecesAsignados(eventoSeleccionado.getId());
                // Recargar jueces disponibles
                cargarJuecesDisponibles();
            } else {
                mostrarMensaje("No se pudo eliminar la asignación", "error");
            }

        } catch (SQLException | NumberFormatException e) {
            mostrarMensaje("Error al quitar juez: " + e.getMessage(), "error");
        } catch (Exception e) {
            mostrarMensaje("Error al quitar juez: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleVolverDashboard() {
        stageManager.navegarA("admin-dashboard-view.fxml", "Concurso de Robótica - Dashboard");
    }

    private boolean verificarMaximoJueces(int eventoId, int idCategoria) {
        try {
            ResultSet rs = DatabaseConnection.executeQuery(
                    "SELECT COUNT(*) as total FROM jueces_eventos WHERE id_evento = ? AND id_categoria = ?",
                    eventoId, idCategoria
            );

            if (rs != null && rs.next()) {
                int total = rs.getInt("total");
                rs.close();
                return total < 3;
            }
            if (rs != null) rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }

    private void mostrarMensaje(String texto, String tipo) {
        if (mensajeLabel != null) {
            mensajeLabel.setText(texto);
            if ("error".equals(tipo)) {
                mensajeLabel.setStyle("-fx-text-fill: #e74c3c;");
            } else if ("success".equals(tipo)) {
                mensajeLabel.setStyle("-fx-text-fill: #27ae60;");
            } else {
                mensajeLabel.setStyle("-fx-text-fill: #3498db;");
            }
        } else {
            // Si no hay mensajeLabel, usar un Alert
            Alert alert = new Alert("error".equals(tipo) ? Alert.AlertType.ERROR :
                    "success".equals(tipo) ? Alert.AlertType.INFORMATION :
                            Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText(texto);
            alert.showAndWait();
        }
    }

    // ========== MÉTODOS ORIGINALES PARA GESTIÓN DE COACHES ==========

    private void cargarCoaches() {
        if (tablaCoaches != null) {
            ObservableList<Coach> lista =
                    FXCollections.observableArrayList(
                            coachDAO.obtenerCoachesExcluyendoCategoria(categoriaAdmin)
                    );

            tablaCoaches.setItems(lista);
        }
    }

    @FXML
    public void convertirEnJuez() {
        Coach seleccionado = tablaCoaches.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrar("Selecciona un coach primero");
            return;
        }

        boolean ok = coachDAO.convertirEnJuez(seleccionado.getId());

        if (ok) {
            mostrar("Coach convertido en juez correctamente");
            cargarCoaches(); // refrescar
        } else {
            mostrar("Error al convertir en juez");
        }
    }

    private void mostrar(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}