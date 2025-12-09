package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class SeleccionarCategoriaController {

    @FXML private Button btnPrimaria;
    @FXML private Button btnSecundaria;
    @FXML private Button btnPreparatoria;
    @FXML private Button btnUniversidad;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
    }

    @FXML
    private void handleSeleccionarPrimaria() {
        navegarAEvaluacion("PRIMARIA");
    }

    @FXML
    private void handleSeleccionarSecundaria() {
        navegarAEvaluacion("SECUNDARIA");
    }

    @FXML
    private void handleSeleccionarPreparatoria() {
        navegarAEvaluacion("PREPARATORIA");
    }

    @FXML
    private void handleSeleccionarUniversidad() {
        navegarAEvaluacion("UNIVERSIDAD");
    }

    private void navegarAEvaluacion(String categoria) {
        try {
            // ✅ Guardar la categoría en SessionManager
            SessionManager.setCategoriaEvaluacion(categoria);
            System.out.println("DEBUG: Categoría guardada en SessionManager: " + categoria);

            // ✅ Navegar a la vista de evaluación usando StageManager
            stageManager.navegarA("evaluarproyecto-view.fxml",
                    "Concurso de Robótica - Evaluar Proyectos - " + categoria);

        } catch (Exception e) {
            ErrorHandler.mostrarError("Error", "No se pudo cargar la vista de evaluación: " + e.getMessage(),
                    stageManager.getPrimaryStage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleVolverAlDashboard() {
        // ✅ Usar StageManager para volver
        stageManager.navegarA("juez-dashboard-view.fxml",
                "Concurso de Robótica - Panel del Juez");
    }
}