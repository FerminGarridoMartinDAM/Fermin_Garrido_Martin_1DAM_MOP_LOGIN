package com.org.fermin_garrido_martin_login2evaluacion_mop.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

/* =========================================================================
 * CLASE ABSTRACTA USUARIO
 * Plantilla base con los atributos comunes. Al ser abstracta, no se puede
 * instanciar directamente, garantizando que un usuario siempre tenga un rol
 * definido (Administrador o Trabajador).
 * ========================================================================= */
public abstract class Usuario implements Serializable {

    private String nombre;
    private String apellido;
    private String dni;
    private String correo;
    private String password;

    @Override
    public String toString() {
        return apellido + ", " + nombre + " (" + dni + ")";
    }
}