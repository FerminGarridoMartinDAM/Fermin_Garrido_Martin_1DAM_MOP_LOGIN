package com.org.fermin_garrido_martin_login2evaluacion_mop;

import javafx.application.Application;

/**
 * CLASE LAUNCHER (El Truco de JavaFX)
 * Esta clase sirve como punto de entrada (Main real) de la aplicación.
 * Separar el main() de la clase que hereda de Application evita errores
 * de "JavaFX runtime components are missing" al empaquetar el proyecto en un .jar.
 */
public class Launcher {
    public static void main(String[] args) {
        // Simplemente le pasamos el relevo a nuestra clase principal de la interfaz
        Application.launch(Main.class, args);
    }
}