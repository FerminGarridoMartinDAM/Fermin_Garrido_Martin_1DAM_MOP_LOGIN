package com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

import com.org.fermin_garrido_martin_login2evaluacion_mop.data.DataSet;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Administrador;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Usuario;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.EfectosVisuales;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorAlertas;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorVentanas;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

/*
 * CLASE LOGIN (Puerta de Acceso)
 * Es el punto de partida de la aplicación y se encarga del "Enrutamiento" (Routing),
 * es decir, decidir a qué pantalla mandar al usuario según quién sea.
 */
public class LoginViewController implements Initializable {

    // --- ELEMENTOS DE LA INTERFAZ ---
    @FXML private TextField editDni;
    @FXML private PasswordField editPass;
    @FXML private Button btnLogin;

    // --- CICLO DE VIDA ---
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        acciones();
    }

    // =========================================================================
    // ÍNDICE DE EVENTOS
    // =========================================================================
    private void acciones() {
        // Aplicamos la sombra visual al botón para mantener la estética global
        EfectosVisuales.aplicarSombra(btnLogin);
        btnLogin.setDefaultButton(true); //Para que sirva el enter en el boton
        // Conectamos el clic del botón
        btnLogin.setOnAction(event -> procesarLogin());
    }

    // =========================================================================
    // LÓGICA DE NEGOCIO
    // =========================================================================

    private void procesarLogin() {
        // 1. Extraemos los datos tecleados
        String dni = editDni.getText();
        String pass = editPass.getText();
        // 2. Validación de Frontera Básica
        // Impedimos saturar al sistema con peticiones vacías
        if (dni.isEmpty() || pass.isEmpty()) {
            GestorAlertas.avisoCamposIncompletos();
            return; // Cortamos la ejecución aquí
        }
        // 3. Petición al Cerebro Global (DataSet):
        // Le pasamos las credenciales para que las busque en la lista de usuarios activa.
        // Si no encuentra a nadie con esa combinación, nos devolverá un valor nulo ('null').
        Usuario usuarioValido = DataSet.realizarLogin(dni, pass);

        if (usuarioValido != null) {
            // 4. ¡Acceso concedido! Guardamos quién es el usuario de forma global
            // para que el resto de las pantallas (como "Ver MIS fichajes") sepan de quién hablar.
            DataSet.setUsuarioLogueado(usuarioValido);
            // 5. ENRUTAMIENTO (Routing) usando POLIMORFISMO:
            // "instanceof" averigua si el usuario que ha entrado pertenece a la clase hija Administrador.
            if (usuarioValido instanceof Administrador) {
                // Es el Jefe: Usamos nuestra utilidad para abrir el mega-panel
                GestorVentanas.abrirVentana("admin-view.fxml", "Panel de Administración");

            } else {
                // Es un Trabajador: Abrimos su terminal simple
                GestorVentanas.abrirVentana("trabajador-view.fxml", "Terminal de Fichaje");

            }
            // 6. Finalmente, usamos nuestra herramienta para destruir esta ventana de Login,
            // ya que el usuario ya está dentro de la aplicación y esta pantalla no sirve para nada más.
            GestorVentanas.cerrarVentana(btnLogin);

        } else {
            // Si el DataSet devolvió null, significa que las credenciales no cruzaron correctamente
            // con nuestra "base de datos" (el archivo JSON cargado en memoria).
            GestorAlertas.errorLogin();

        }
    }
}