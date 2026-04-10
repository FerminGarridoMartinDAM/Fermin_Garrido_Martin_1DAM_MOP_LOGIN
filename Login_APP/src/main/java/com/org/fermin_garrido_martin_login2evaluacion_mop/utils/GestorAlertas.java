package com.org.fermin_garrido_martin_login2evaluacion_mop.utils;

import javafx.scene.control.Alert;

public class GestorAlertas {

    // --- EL MÉTODO mAIN ---
    // Este hace el trabajo sucio. Nadie fuera de esta clase puede llamarlo.
    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.show();
    }

    // ==========================================
    // --- ALERTAS DEL SISTEMA (Públicas) ---
    // ==========================================

    // --- Errores Generales ---
    public static void errorFalloSistema() {
        mostrar(Alert.AlertType.ERROR, "Fallo del Sistema", "No se pudo cargar la interfaz solicitada. Contacte con soporte.");
    }

    // --- Alertas de Login ---
    public static void errorLogin() {
        mostrar(Alert.AlertType.ERROR, "Acceso Denegado", "DNI o contraseña incorrectos.");
    }

    public static void avisoRegistroDeshabilitado() {
        mostrar(Alert.AlertType.INFORMATION, "Aviso", "El registro está deshabilitado. Solicite acceso al administrador.");
    }

    // --- Alertas del Administrador ---
    public static void avisoCamposIncompletos() {
        mostrar(Alert.AlertType.WARNING, "Datos Incompletos", "Por favor, rellene todos los campos del formulario.");
    }

    public static void infoAltaCorrecta() {
        mostrar(Alert.AlertType.INFORMATION, "Alta Completada", "El nuevo trabajador ha sido registrado con éxito.");
    }

    public static void errorDniDuplicado() {
        mostrar(Alert.AlertType.ERROR, "Error de Registro", "Ya existe un trabajador registrado con ese DNI.");
    }

    public static void avisoSeleccionVacia() {
        mostrar(Alert.AlertType.WARNING, "Selección Requerida", "Por favor, seleccione un usuario de la lista antes de continuar.");
    }

    public static void errorBorrarAdmin() {
        mostrar(Alert.AlertType.ERROR, "Operación Denegada", "No es posible eliminar la cuenta del Administrador principal del sistema.");
    }

    // --- Alertas del Trabajador ---
    public static void infoFichajeCorrecto() {
        mostrar(Alert.AlertType.INFORMATION, "Fichaje Registrado", "Tu fichaje se ha guardado correctamente.");
    }

    public static void errorFichaje() {
        mostrar(Alert.AlertType.ERROR, "Error de Sistema", "No se pudo registrar el fichaje. Revisa el archivo de registro.");
    }
}