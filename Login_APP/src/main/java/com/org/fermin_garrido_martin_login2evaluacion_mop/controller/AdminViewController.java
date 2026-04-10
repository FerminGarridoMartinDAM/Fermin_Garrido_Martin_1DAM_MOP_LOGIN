package com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

import com.org.fermin_garrido_martin_login2evaluacion_mop.data.DataSet;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Trabajador;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Usuario;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.EfectosVisuales;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorAlertas;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorVentanas;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/*
 * CLASE ADMINISTRADOR (Panel de Control)
 */
public class AdminViewController implements Initializable {

    // --- ELEMENTOS DE LA INTERFAZ ---
    @FXML private TextField editNombre, editApellidos, editDni, editCorreo;
    @FXML private PasswordField editPass;
    @FXML private ListView<Usuario> listViewUsuarios;
    private ObservableList<Usuario> listaUsuarios;
    @FXML private Button btnAlta, btnBaja, btnVerFichajes, btnVerDetalles, btnCerrarSesion;
    @FXML private Button btnBorrarTodoFichajes, btnBorrarTodoUsuarios;

    // --- CICLO DE VIDA ---
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaUsuarios = DataSet.getListaUsuarios();
        listViewUsuarios.setItems(listaUsuarios);
        acciones();
    }

    // =========================================================================
    // En el metodo acciones en vez de desarrollar la logica he incluido los metodos
    // y la logica la he desarrollado abajo para que se vea mas claro.
    // =========================================================================
    private void acciones() {
        EfectosVisuales.aplicarSombra(btnAlta, btnBaja, btnVerFichajes, btnVerDetalles, btnCerrarSesion, btnBorrarTodoFichajes, btnBorrarTodoUsuarios);
        btnAlta.setDefaultButton(true); // Esto hace que el intro sirva en este boton.
        btnAlta.setOnAction(event -> darDeAltaUsuario());
        btnBaja.setOnAction(event -> eliminarUsuarioSeleccionado());
        btnVerFichajes.setOnAction(event -> verFichajesGlobales());
        btnVerDetalles.setOnAction(event -> verDetallesUsuario());
        btnBorrarTodoFichajes.setOnAction(event -> purgarFichajes());
        btnBorrarTodoUsuarios.setOnAction(event -> purgarUsuarios());
        btnCerrarSesion.setOnAction(event -> cerrarSesionAdmin());
    }

    // =========================================================================
    // LÓGICA DE NEGOCIO
    // =========================================================================

    private void darDeAltaUsuario() {
        // 1. Validación de Frontera (Front-end):
        // Evitamos molestar al Cerebro (DataSet) si el usuario se ha dejado algún campo vital en blanco.
        if (editNombre.getText().isEmpty() || editDni.getText().isEmpty() || editCorreo.getText().isEmpty() || editPass.getText().isEmpty()) {
            GestorAlertas.avisoCamposIncompletos();
            return; // Cortamos la ejecución aquí mismo. No seguimos bajando.
        }

        // 2. Instanciamos el modelo Trabajador con los datos crudos del formulario
        Trabajador nuevoTrabajador = new Trabajador(editNombre.getText(), editApellidos.getText(), editDni.getText(), editCorreo.getText(), editPass.getText());

        // 3. Petición al Cerebro (Back-end):
        // El DataSet intentará añadirlo. Nos devolverá 'false' si el DNI ya existía en la lista.
        if (DataSet.agregarUsuario(nuevoTrabajador)) {
            GestorAlertas.infoAltaCorrecta();
            vaciarCampos(); // Limpieza estética tras el éxito para poder meter a otro trabajador
        } else {
            GestorAlertas.errorDniDuplicado();
        }
    }


    private void eliminarUsuarioSeleccionado() {
        // 1. Preguntamos al ListView visual qué objeto tiene marcado en azul con el ratón
        Usuario seleccionado = listViewUsuarios.getSelectionModel().getSelectedItem();

        // 2. Si pulsaron el botón sin haber seleccionado a nadie, avisamos y cortamos
        if (seleccionado == null) {
            GestorAlertas.avisoSeleccionVacia();
            return;
        }

        // 3. Creamos una alerta personalizada para pedir confirmación manual
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        dialogo.setTitle("Confirmar Baja");
        // Usamos .getNombre() para dar un trato personalizado ("¿Eliminar a Fermín?")
        dialogo.setContentText("¿Estás seguro de eliminar a " + seleccionado.getNombre() + "?");

        // 4. Congelamos la ejecución y recogemos la decisión del usuario en la variable 'respuesta'
        Optional<ButtonType> respuesta = dialogo.showAndWait();

        // 5. Verificamos que haya pulsado un botón (isPresent) y que además ese botón sea el de "Aceptar" (OK)
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            // Intentamos que el DataSet lo borre.
            if (DataSet.eliminarUsuario(seleccionado)) {
                // Si hubo éxito, quitamos la selección visual azul que se había quedado "flotando" en la lista
                listViewUsuarios.getSelectionModel().clearSelection();
            } else {
                // Si el DataSet devuelve false, es porque la regla de negocio impidió el borrado
                // (Ej: El Administrador intentó borrarse a sí mismo).
                GestorAlertas.errorBorrarAdmin();
            }
        }
    }

    private void verFichajesGlobales() {
        // 1. Le pedimos al DataSet que nos lea TODO el horas.txt y nos lo dé en un solo String gigante
        String historico = DataSet.obtenerRegistroFichajes();

        // 2. Preparamos la ventana de información
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Histórico Global");
        dialog.setHeaderText("Registro Completo de Entradas y Salidas");

        // 3. Usamos un TextArea en lugar de un texto normal.
        // Esto permite que el texto largo tenga barras de desplazamiento y se pueda copiar.
        TextArea textArea = new TextArea(historico);
        textArea.setEditable(false); // Para que no puedan modificar el texto por error
        textArea.setWrapText(true);  // Para que el texto baje a la siguiente línea si no cabe

        // 4. Incrustamos el cuadro de texto dentro del área de contenido de nuestra alerta y la mostramos
        dialog.getDialogPane().setContent(textArea);
        dialog.showAndWait();
    }

    private void verDetallesUsuario() {
        // 1. Recuperamos el usuario seleccionado (igual que en la eliminación)
        Usuario seleccionado = listViewUsuarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            GestorAlertas.avisoSeleccionVacia();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detalles del Usuario");
        alert.setHeaderText("Ficha de Empleado");

        // 2. String.format() es una herramienta brutal para construir textos limpios.
        // Los %s son "huecos" que se rellenan en orden exacto con las variables puestas después de la coma.
        String detalles = String.format("Nombre: %s\nApellidos: %s\nDNI: %s\nCorreo: %s\nClave (Temporal): %s",
                seleccionado.getNombre(), seleccionado.getApellido(), seleccionado.getDni(), seleccionado.getCorreo(), seleccionado.getPassword());

        alert.setContentText(detalles);
        alert.showAndWait();
    }

    private void purgarFichajes() {
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        dialogo.setTitle("PELIGRO: Borrado masivo");
        dialogo.setHeaderText("Vas a eliminar TODO el historial de horas.");

        Optional<ButtonType> respuesta = dialogo.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            // El DataSet ordenará al FileController borrar el archivo físico .txt
            DataSet.vaciarRegistroFichajes();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setHeaderText(null);
            info.setContentText("El historial de fichajes ha sido eliminado.");
            info.show();
        }
    }

    private void purgarUsuarios() {
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        dialogo.setTitle("PELIGRO EXTREMO: Purga de Plantilla");
        dialogo.setHeaderText("Solo tu cuenta actual sobrevivirá. ¿Proceder?");

        Optional<ButtonType> respuesta = dialogo.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            // El DataSet vaciará la lista por completo y volverá a introducir únicamente a este Admin
            DataSet.purgarTodosLosUsuarios();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setHeaderText(null);
            info.setContentText("Todos los usuarios han sido eliminados del sistema.");
            info.show();
        }
    }

    private void cerrarSesionAdmin() {
        // 1. Le decimos al Cerebro que ya no hay nadie conectado a la aplicación
        DataSet.setUsuarioLogueado(null);

        // 2. Reutilizamos nuestro Gestor de Ventanas para enrutar al Login y matar esta ventana
        GestorVentanas.abrirVentana("login-view.fxml", "Sistema de Fichajes - Login");
        GestorVentanas.cerrarVentana(btnCerrarSesion);
    }

    // --- UTILIDADES PRIVADAS ---

    // Método de limpieza visual. Se llama después de un Alta exitosa para vaciar los TextField.
    private void vaciarCampos() {
        editNombre.clear();
        editApellidos.clear();
        editDni.clear();
        editCorreo.clear();
        editPass.clear();
    }
}