package com.org.fermin_garrido_martin_login2evaluacion_mop.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/*
 * CLASE GESTOR DE VENTANAS
 * Antes lo haciamos en cada ventana asique he decidido hacerlo en una clase utils para no repetir codigo.
 * Centraliza la apertura y cierre de pantallas. Evita repetir el bloque
 * try-catch del FXMLLoader en todos los controladores.
 */
public class GestorVentanas {

    // 1. Cierra la ventana actual usando cualquier elemento visual que esté dentro de ella
    public static void cerrarVentana(Node nodoCualquiera) {
        Stage stageActual = (Stage) nodoCualquiera.getScene().getWindow();
        stageActual.close();
    }

    // 2. Abre una ventana normal (como el Login o el panel de Admin)
    public static void abrirVentana(String archivoFxml, String titulo) {
        try {
            Stage stage = new Stage();
            FXMLLoader loader = new FXMLLoader(GestorVentanas.class.getResource("/com/org/fermin_garrido_martin_login2evaluacion_mop/" + archivoFxml));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            GestorAlertas.errorFalloSistema();
            e.printStackTrace();
        }
    }

    // 3. Abre una ventana emergente y congela la pantalla de atrás hasta que se cierre (Ej: Cambiar Contraseña)
    public static void abrirVentanaEmergente(String archivoFxml, String titulo) {
        try {
            Stage stage = new Stage();
            FXMLLoader loader = new FXMLLoader(GestorVentanas.class.getResource("/com/org/fermin_garrido_martin_login2evaluacion_mop/" + archivoFxml));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            GestorAlertas.errorFalloSistema();
            e.printStackTrace();
        }
    }
}