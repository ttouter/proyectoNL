package com.example.concursorobotica;

public class SessionManager {
    private static String nombreUsuario;
    private static String emailUsuario;
    private static String tipoUsuario;
    private static int idUsuario;
    private static boolean esCoachComoJuez = false;

    // ===== NUEVOS ATRIBUTOS PARA MANEJAR CATEGORÍA DE EVALUACIÓN =====
    private static String categoriaEvaluacion;
    private static String vistaAnterior; // Opcional: para navegación

    public static void setUsuarioActual(String nombre, String email, String tipo) {
        nombreUsuario = nombre;
        emailUsuario = email;
        tipoUsuario = tipo;
        // 🚨 CAMBIO: Eliminar log de sesión iniciada
        // System.out.println("👤 Sesión iniciada: " + nombre + " (" + tipo + ")");
    }

    public static void setUsuarioActual(String nombre, String email, String tipo, int id) {
        nombreUsuario = nombre;
        emailUsuario = email;
        tipoUsuario = tipo;
        idUsuario = id;
        // 🚨 CAMBIO: Eliminar log de sesión iniciada
        // System.out.println("👤 Sesión iniciada: " + nombre + " (" + tipo + ") ID: " + id);
    }

    public static String getNombreUsuario() {
        return nombreUsuario != null ? nombreUsuario : "Usuario";
    }

    public static String getEmailUsuario() {
        return emailUsuario != null ? emailUsuario : "";
    }

    public static String getTipoUsuario() {
        return tipoUsuario != null ? tipoUsuario : "";
    }

    public static int getIdUsuario() {
        return idUsuario;
    }

    public static void setIdUsuario(int id) {
        idUsuario = id;
    }

    // ✅ NUEVOS MÉTODOS PARA MANEJAR COACHES COMO JUECES
    public static void setEsCoachComoJuez(boolean valor) {
        esCoachComoJuez = valor;
        // 🚨 CAMBIO: Eliminar log
        // if (valor) {
        //     System.out.println("🎯 Coach configurado como juez: " + nombreUsuario);
        // }
    }

    public static boolean isCoachComoJuez() {
        return esCoachComoJuez;
    }

    // ✅ MÉTODO PARA VERIFICAR SI PUEDE ACCEDER AL DASHBOARD DE JUEZ
    public static boolean puedeAccederComoJuez() {
        return "JUEZ".equals(tipoUsuario) ||
                "COACH_AS_JUEZ".equals(tipoUsuario) ||
                esCoachComoJuez;
    }

    // ✅ MÉTODO PARA OBTENER EL ROL DE VISUALIZACIÓN
    public static String getRolVisualizacion() {
        if (esCoachComoJuez || "COACH_AS_JUEZ".equals(tipoUsuario)) {
            return "Juez (Coach)";
        }
        return tipoUsuario;
    }

    // ✅ MÉTODO PARA VERIFICAR SI ES COACH ORIGINAL
    public static boolean esCoachOriginal() {
        return "COACH".equals(tipoUsuario) || "COACH_AS_JUEZ".equals(tipoUsuario);
    }

    // ===== MÉTODOS PARA CATEGORÍA DE EVALUACIÓN =====
    public static void setCategoriaEvaluacion(String categoria) {
        categoriaEvaluacion = categoria;
    }

    public static String getCategoriaEvaluacion() {
        return categoriaEvaluacion;
    }

    public static void limpiarCategoriaEvaluacion() {
        categoriaEvaluacion = null;
    }

    // Opcional: métodos para navegación entre vistas
    public static void setVistaAnterior(String vista) {
        vistaAnterior = vista;
    }

    public static String getVistaAnterior() {
        return vistaAnterior;
    }

    public static void limpiarVistaAnterior() {
        vistaAnterior = null;
    }

    public static void cerrarSesion() {
        // 🚨 CAMBIO: Eliminar log de sesión cerrada
        // System.out.println("👋 Sesión cerrada: " + nombreUsuario);
        nombreUsuario = null;
        emailUsuario = null;
        tipoUsuario = null;
        idUsuario = 0;
        esCoachComoJuez = false;
        // Limpiar también la categoría de evaluación
        limpiarCategoriaEvaluacion();
        limpiarVistaAnterior();
    }

    public static boolean isLoggedIn() {
        return nombreUsuario != null && !nombreUsuario.isEmpty();
    }
}