package com.org.fermin_garrido_martin_login2evaluacion_mop.utils;

import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;

/*
 * CLASE EFECTOS VISUALES
 * Utilidad pública para centralizar cambios estéticos de JavaFX.
 */
public class EfectosVisuales {

    // Los tres puntos (...) significan 'varargs' (argumentos variables).
    // Nos permite pasarle 1 botón, o 10 separados por comas, y Java lo
    // interpretará internamente como un Array (Button[] botones).
    public static void aplicarSombra(Button... botones) {

        // Creamos el objeto de sombra pesada una única vez
        DropShadow shadow = new DropShadow();

        // Recorremos el Array de botones que nos han pasado
        for (Button btn : botones) {
            // Usamos expresiones Lambda (->) para asignar eventos en 1 línea.
            // Si el ratón entra, pone la sombra. Si sale, manda 'null' para quitarla.
            btn.setOnMouseEntered(event -> btn.setEffect(shadow));
            btn.setOnMouseExited(event -> btn.setEffect(null));
        }
    }
}