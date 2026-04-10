package com.org.fermin_garrido_martin_login2evaluacion_mop.data;

import com.org.fermin_garrido_martin_login2evaluacion_mop.controller.FileController;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Administrador;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Optional;

/*
 * CLASE DATASET (El Cerebro Global)
 * Actúa como puente entre la Interfaz Gráfica (Controladores) y el Disco Duro (FileController).
 * Mantiene los datos vivos en la memoria RAM mientras la aplicación está abierta.
 */
public class DataSet {

    // --- VARIABLES GLOBALES ---

    // Usamos ObservableList porque a JavaFX le encanta.
    // Si añadimos o borramos a alguien de aquí, las tablas y listas de la pantalla se actualizan solas.
    private static ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();

    // Nuestro trabajador incansable que lee y escribe en los .json y .txt
    private static FileController fileController = new FileController();

    // Variable CRUCIAL: Guarda en memoria quién está usando la aplicación ahora mismo (Sesión)
    private static Usuario usuarioLogueado = null;

    // --- 1. INICIO Y GESTIÓN GENERAL ---

    public static void cargarDatosIniciales() {
        // 1. Le decimos al FileController que lea los JSON y meta a todos en nuestra lista visible
        listaUsuarios.setAll(fileController.cargarUsuarios());

        // 2. Medida de seguridad: Si la lista está vacía (es la primera vez que se abre el programa
        // o alguien ha purgado el sistema), creamos un Jefe Supremo por defecto para no quedarnos fuera.
        //Lo he creado con admin en todos los campos porque es mas comodo de logear
        if (listaUsuarios.isEmpty()) {
            Administrador adminJefe = new Administrador("admin", "admin", "admin", "admin", "admin");
            listaUsuarios.add(adminJefe);
            fileController.guardarUsuarios(listaUsuarios);
        }
    }

    public static ObservableList<Usuario> getListaUsuarios() {
        return listaUsuarios;
    }

    public static Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void setUsuarioLogueado(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    public static Usuario realizarLogin(String dniAportado, String pass) {
        // Magia de Java 8 (Streams): Filtramos buscando coincidencia exacta de DNI y Contraseña
        Optional<Usuario> usuarioOptional = listaUsuarios.stream()
                .filter(u -> u.getDni().equalsIgnoreCase(dniAportado) && u.getPassword().equals(pass))
                .findFirst(); // Nos quedamos con el primero que coincida

        // Si lo encuentra, devuelve el Usuario. Si no, devuelve null (y el login fallará)
        return usuarioOptional.orElse(null);
    }

    // --- 2. FUNCIONES DEL ADMINISTRADOR ---

    public static boolean agregarUsuario(Usuario nuevoUsuario) {
        // Defensa: anyMatch comprueba si ALGÚN usuario de la lista ya tiene ese DNI.
        // Usamos equalsIgnoreCase para que "123A" y "123a" se consideren el mismo DNI.
        boolean existe = listaUsuarios.stream().anyMatch(u -> u.getDni().equalsIgnoreCase(nuevoUsuario.getDni()));

        if (existe) return false; // Cortamos la ejecución, el DNI está duplicado

        // Si sobrevive al filtro, lo añadimos y guardamos los cambios en el JSON
        listaUsuarios.add(nuevoUsuario);
        fileController.guardarUsuarios(listaUsuarios);
        return true;
    }

    public static boolean eliminarUsuario(Usuario usuarioAborrar) {
        // El Escudo del Jefe: Si intentan borrar a la cuenta maestra, lo bloqueamos.
        // Esto evita que un administrador despistado borre a todo el mundo y el sistema muera.
        if (usuarioAborrar.getCorreo().equals("admin")) return false;

        listaUsuarios.remove(usuarioAborrar);
        fileController.guardarUsuarios(listaUsuarios);
        return true;
    }

    public static String obtenerRegistroFichajes() {
        return fileController.leerFichajes();
    }

    // --- Funciones "Nucleares" (Destrucción Masiva) ---

    public static boolean vaciarRegistroFichajes() {
        // Simplemente le dice al FileController que elimine el archivo horas.txt
        return fileController.borrarTodosFichajes();
    }

    public static boolean purgarTodosLosUsuarios() {
        if (usuarioLogueado == null) return false;

        // ¡EL ESCUDO! Guardamos al admin que ha pulsado el botón en una variable segura
        Usuario adminSalvavidas = usuarioLogueado;

        listaUsuarios.clear(); // Aniquilamos la lista entera en memoria
        listaUsuarios.add(adminSalvavidas); // Volvemos a meter únicamente al superviviente

        // Al sobrescribir el archivo JSON con esta lista (que ahora solo tiene 1 persona),
        // borramos a todos los demás del disco duro para siempre.
        fileController.guardarUsuarios(listaUsuarios);

        return true;
    }

    // --- 3. FUNCIONES DEL TRABAJADOR Y SEGURIDAD ---

    public static boolean registrarFichaje() {
        // Verificamos que no se intente fichar "al aire". Tiene que haber alguien logueado.
        if (usuarioLogueado == null) return false;
        return fileController.registrarFichaje(usuarioLogueado);
    }

    public static String obtenerMisFichajes() {
        if (usuarioLogueado == null) return "Error: No hay sesión activa.";
        // Le pasamos el usuario completo al FileController para que filtre el .txt
        return fileController.leerMisFichajes(usuarioLogueado);
    }

    // --- MÉTODO DE SEGURIDAD: Cambiar Contraseña ---
    public static boolean cambiarContrasena(String nombreAportado, String passAntigua, String passNueva) {
        if (usuarioLogueado == null) return false;

        // Doble factor de autenticación manual:
        // 1. El nombre escrito debe coincidir con el nombre real (ignorando mayúsculas/minúsculas).
        // 2. La contraseña antigua escrita debe ser EXACTA a la que tiene el usuario ahora.
        if (usuarioLogueado.getNombre().equalsIgnoreCase(nombreAportado) &&
                usuarioLogueado.getPassword().equals(passAntigua)) {

            usuarioLogueado.setPassword(passNueva); // Cambiamos la clave en la memoria RAM
            fileController.guardarUsuarios(listaUsuarios); // Volcamos toda la lista al JSON para hacerlo permanente

            return true;
        }

        return false; // Si falla el nombre o la clave antigua, denegamos el acceso
    }
}