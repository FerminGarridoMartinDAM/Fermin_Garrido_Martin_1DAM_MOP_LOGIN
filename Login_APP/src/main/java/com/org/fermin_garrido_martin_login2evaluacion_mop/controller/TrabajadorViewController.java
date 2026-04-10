package com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

import com.org.fermin_garrido_martin_login2evaluacion_mop.data.DataSet;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Usuario;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.EfectosVisuales;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorAlertas;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorVentanas;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/*
 * CLASE TRABAJADOR
 */
public class TrabajadorViewController implements Initializable {

    // --- ELEMENTOS DE LA INTERFAZ ---
    @FXML private Label textBienvenida;
    @FXML private Button btnFichar;
    @FXML private Button btnVerMisFichajes;
    @FXML private Button btnCambiarPass;
    @FXML private Button btnCerrarSesion;

    // --- CICLO DE VIDA ---
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initGUI();
        acciones();
    }

    private void initGUI() {
        // Obtenemos de la memoria (DataSet) quién es el usuario que acaba de entrar
        Usuario usuarioActual = DataSet.getUsuarioLogueado();

        // Si existe, personalizamos el título de la pantalla
        if (usuarioActual != null && textBienvenida != null) {
            textBienvenida.setText("Bienvenido/a, " + usuarioActual.getNombre());
        }
        // Le decimos al sistema que seleccione el texto de bienvenida en su lugar , para que no se fiche automatico al pulsar intro.
        Platform.runLater(() -> textBienvenida.requestFocus());
    }

    // =========================================================================
    // ÍNDICE DE EVENTOS
    // =========================================================================
    private void acciones() {
        EfectosVisuales.aplicarSombra(btnFichar, btnVerMisFichajes, btnCambiarPass, btnCerrarSesion);

        btnFichar.setOnAction(event -> registrarFichajeDiario());
        btnVerMisFichajes.setOnAction(event -> mostrarHistorialPersonal());
        btnCambiarPass.setOnAction(event -> abrirVentanaSeguridad());
        btnCerrarSesion.setOnAction(event -> cerrarSesionTrabajador());
    }

    // =========================================================================
    // LÓGICA DE NEGOCIO
    // =========================================================================

    private void registrarFichajeDiario() {
        // 1. Le decimos al DataSet que el usuario actual quiere fichar.
        // Él se encargará de pedirle al FileController que escriba la hora en el .txt
        boolean exito = DataSet.registrarFichaje();

        // 2. Avisamos al usuario del resultado
        if (exito) {
            GestorAlertas.infoFichajeCorrecto();
        } else {
            GestorAlertas.errorFichaje();
        }
    }

    private void mostrarHistorialPersonal() {
        // 1. Pedimos al DataSet que nos devuelva un String solo con nuestras líneas del .txt
        String misFichajes = DataSet.obtenerMisFichajes();

        // 2. Preparamos una ventana informativa
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Mis Fichajes");
        dialog.setHeaderText("Tu historial personal de registro");

        // 3. Metemos el texto en un TextArea para que se pueda hacer scroll y copiar
        TextArea textArea = new TextArea(misFichajes);
        textArea.setEditable(false);
        textArea.setWrapText(true);

        // 4. Mostramos la ventana y pausamos la ejecución hasta que la cierre
        dialog.getDialogPane().setContent(textArea);
        dialog.showAndWait();
    }

    private void abrirVentanaSeguridad() {
        // Usamos nuestra utilidad de GestorVentanas.
        // Al usar 'abrirVentanaEmergente', esta pantalla del Trabajador se quedará
        // inactiva de fondo hasta que el usuario termine en la ventanita de la contraseña.
        GestorVentanas.abrirVentanaEmergente("cambiar-pass-view.fxml", "Seguridad de la Cuenta");
    }

    private void cerrarSesionTrabajador() {
        // 1. Destruimos la sesión actual en la memoria del DataSet
        DataSet.setUsuarioLogueado(null);

        // 2. Usamos el GestorVentanas para volver a la pantalla inicial
        GestorVentanas.abrirVentana("login-view.fxml", "Sistema de Fichajes - Login");

        // 3. Destruimos esta ventana del Trabajador pasándole su propio botón de cerrar sesión
        GestorVentanas.cerrarVentana(btnCerrarSesion);
    }
}