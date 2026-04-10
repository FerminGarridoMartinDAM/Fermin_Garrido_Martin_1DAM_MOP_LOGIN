package com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

import com.org.fermin_garrido_martin_login2evaluacion_mop.data.DataSet;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.EfectosVisuales;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorAlertas;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorVentanas;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/*
 * CLASE CAMBIAR CONTRASEÑA (Subventana emergente)
 */
public class CambiarPassViewController implements Initializable {

    // --- ELEMENTOS DE LA INTERFAZ ---
    @FXML private TextField editNombreConfirma;
    @FXML private PasswordField editPassAntigua;
    @FXML private PasswordField editPassNueva;
    @FXML private Button btnGuardarPass;
    @FXML private Button btnCancelar;

    // --- CICLO DE VIDA ---
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        acciones();
    }

    // =========================================================================
    // ÍNDICE DE EVENTOS
    // =========================================================================
    private void acciones() {
        EfectosVisuales.aplicarSombra(btnGuardarPass, btnCancelar);

        btnGuardarPass.setOnAction(event -> procesarCambioPassword());
        btnCancelar.setOnAction(event -> cancelarYcerrar());
    }

    // =========================================================================
    // LÓGICA DE NEGOCIO
    // =========================================================================

    private void procesarCambioPassword() {
        // 1. Extraemos los datos tecleados en el formulario
        String nombre = editNombreConfirma.getText();
        String passVieja = editPassAntigua.getText();
        String passNueva = editPassNueva.getText();

        // 2. Validación Básica: Impedir enviar datos si faltan campos
        if (nombre.isEmpty() || passVieja.isEmpty() || passNueva.isEmpty()) {
            GestorAlertas.avisoCamposIncompletos();
            return; // Cortamos el método aquí
        }

        // 3. Validación de Seguridad (Back-end):
        // El DataSet comprobará si el nombre y la clave vieja coinciden con el usuario actual.
        // Si coinciden, la cambiará por la nueva en el JSON y devolverá true.
        boolean exito = DataSet.cambiarContrasena(nombre, passVieja, passNueva);

        if (exito) {
            // Preparamos el aviso de éxito
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Éxito");
            info.setHeaderText(null);
            info.setContentText("Tu contraseña ha sido actualizada y guardada.");

            // Pausamos el programa hasta que el usuario confirme haberlo leído
            Optional<ButtonType> respuesta = info.showAndWait();

            // Si le dio a OK, cerramos la ventanita emergente para devolverle el control
            // a la pantalla del Trabajador que estaba detrás esperando.
            if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
                GestorVentanas.cerrarVentana(btnGuardarPass);
            }

        } else {
            // Si la clave antigua o el nombre estaban mal, mostramos el error (sin pausar)
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Acceso Denegado");
            error.setHeaderText("Fallo de Seguridad");
            error.setContentText("El nombre o la contraseña actual no coinciden con nuestros registros.");
            error.show();
        }
    }

    private void cancelarYcerrar() {
        // Usamos la utilidad para destruir esta ventana sin guardar nada
        GestorVentanas.cerrarVentana(btnCancelar);
    }
}