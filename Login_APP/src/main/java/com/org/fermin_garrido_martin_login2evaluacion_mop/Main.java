package com.org.fermin_garrido_martin_login2evaluacion_mop;

import com.org.fermin_garrido_martin_login2evaluacion_mop.data.DataSet;
import com.org.fermin_garrido_martin_login2evaluacion_mop.utils.GestorAlertas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        // 1. CARGA DE DATOS (Crucial)
        // Despertamos al Cerebro Global para que lea el JSON y el TXT
        // ANTES de cargar cualquier pantalla.
        DataSet.cargarDatosIniciales();

        // 2. CARGA DE LA INTERFAZ
        try {
            // Buscamos el archivo FXML de la primera pantalla (El Login)
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/com/org/fermin_garrido_martin_login2evaluacion_mop/login-view.fxml"));

            // Creamos la escena con las dimensiones por defecto
            Scene scene = new Scene(fxmlLoader.load());

            // Configuramos la ventana (Stage)
            stage.setTitle("Sistema de Fichajes - Acceso");
            stage.setResizable(false); // Opcional: evita que el usuario deforme la ventana
            stage.setScene(scene);

            // ¡Mostramos la aplicación al usuario!
            stage.show();

        } catch (IOException e) {
            // Si el archivo FXML no se encuentra o está mal escrito, avisamos y mostramos el error en consola
            GestorAlertas.errorFalloSistema();
            System.err.println("Error crítico al cargar login-view.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }


}