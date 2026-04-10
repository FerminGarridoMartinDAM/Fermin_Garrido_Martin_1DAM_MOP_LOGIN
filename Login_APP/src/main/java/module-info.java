module com.org.fermin_garrido_martin_login2evaluacion_mop {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires static lombok;

    // Abrir la raíz
    opens com.org.fermin_garrido_martin_login2evaluacion_mop to javafx.fxml;
    exports com.org.fermin_garrido_martin_login2evaluacion_mop;

    // Abrir los controladores para que los FXML puedan verlos
    opens com.org.fermin_garrido_martin_login2evaluacion_mop.controller to javafx.fxml;
    exports com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

    // Da permiso a Gson para leer y escribir tus clases Usuario/Administrador/Trabajador
    opens com.org.fermin_garrido_martin_login2evaluacion_mop.model to com.google.gson, javafx.fxml;
    exports com.org.fermin_garrido_martin_login2evaluacion_mop.model;
}