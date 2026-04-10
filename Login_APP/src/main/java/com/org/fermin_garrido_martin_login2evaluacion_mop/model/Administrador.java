package com.org.fermin_garrido_martin_login2evaluacion_mop.model;

public class Administrador extends Usuario {

    // El constructor recibe los datos y se los pasa a la clase padre usando super()
    public Administrador(String nombre, String apellido, String dni, String correo, String password) {
        super(nombre, apellido, dni, correo, password);
    }

}