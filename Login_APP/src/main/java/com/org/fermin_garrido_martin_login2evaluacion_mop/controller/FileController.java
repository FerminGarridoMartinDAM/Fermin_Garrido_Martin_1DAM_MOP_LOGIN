package com.org.fermin_garrido_martin_login2evaluacion_mop.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Administrador;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Trabajador;
import com.org.fermin_garrido_martin_login2evaluacion_mop.model.Usuario;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASE FILECONTROLLER
 * Es la ÚNICA clase de toda la aplicación que tiene permiso para tocar el disco duro.
 * Esto aisla los posibles errores de lectura/escritura (IOExceptions) en un solo lugar.
 */
public class FileController {

    // Rutas relativas. Se guardarán en la raíz del proyecto.
    private final String RUTA_HORAS = "horas.txt";
    private final String RUTA_ADMINS = "administradores.json";
    private final String RUTA_TRABAJADORES = "trabajadores.json";
    private Gson gson;

    public FileController() {
        // setPrettyPrinting() hace que el JSON resultante tenga saltos de línea y tabulaciones
        // para que sea legible por un humano, en lugar de estar todo en una sola línea.
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // =========================================================================
    // 1. GESTIÓN DE FICHAJES (Archivos de Texto Plano)
    // =========================================================================

    public boolean registrarFichaje(Usuario usuario) {
        // Usamos Try-with-resources (lo que está entre paréntesis).
        // Esto garantiza que Java cierre el archivo automáticamente al terminar, pase lo que pase.
        // El 'true' en FileWriter significa modo "Append" (añadir al final sin borrar lo anterior).
        try (FileWriter fileWriter = new FileWriter(RUTA_HORAS, true);
             BufferedWriter bufferedWriter = new BufferedWriter(fileWriter)) {

            LocalDateTime ahora = LocalDateTime.now();
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss");

            bufferedWriter.write("Fichaje -> Correo: " + usuario.getCorreo() + " | Fecha y hora: " + ahora.format(formato));
            bufferedWriter.newLine(); // Imprescindible para que el siguiente fichaje vaya en la línea de abajo
            return true;

        } catch (IOException excepcion) {
            return false;
        }
    }

    public String leerMisFichajes(Usuario usuario) {
        StringBuilder sb = new StringBuilder(); // Usamos StringBuilder porque es más eficiente que concatenar Strings con '+'
        File archivo = new File(RUTA_HORAS);

        if (!archivo.exists()) return "Aún no tienes ningún fichaje registrado en el sistema.";

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            // Leemos línea a línea hasta que se acabe el archivo (null)
            while ((linea = br.readLine()) != null) {
                // Filtro clave: Solo nos quedamos las líneas que contengan el correo exacto de este usuario
                if (linea.contains("Correo: " + usuario.getCorreo())) {
                    sb.append(linea).append("\n");
                }
            }
        } catch (IOException e) {
            return "Error al leer tu historial.";
        }

        String resultado = sb.toString();
        // Si el archivo existe, pero él no estaba en ninguna línea, la cadena estará vacía
        return resultado.isEmpty() ? "Aún no tienes ningún fichaje registrado en el sistema." : resultado;
    }

    // Método global para que el Administrador lea TODOS los fichajes
    public String leerFichajes() {
        StringBuilder contenidoFichero = new StringBuilder();
        File archivoFichajes = new File(RUTA_HORAS);

        if (!archivoFichajes.exists()) {
            return "Aún no hay ningún fichaje registrado en el sistema.";
        }

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(archivoFichajes))) {
            String lineaActual;
            // Leemos todo el archivo línea a línea sin aplicar ningún filtro
            while ((lineaActual = bufferedReader.readLine()) != null) {
                contenidoFichero.append(lineaActual).append("\n");
            }
        } catch (IOException excepcion) {
            return "Error al leer el archivo de horas.";
        }

        return contenidoFichero.toString();
    }

    public boolean borrarTodosFichajes() {
        File archivo = new File(RUTA_HORAS);
        if (archivo.exists()) {
            return archivo.delete(); // Borramos el archivo físico del disco
        }
        return true;
    }

    // =========================================================================
    // 2. GESTIÓN DE USUARIOS (Archivos JSON)
    // =========================================================================

    public void guardarUsuarios(List<Usuario> listaGlobalUsuarios) {
        // Como tenemos una lista mezclada (Polimorfismo), la separamos en dos
        // listas específicas para que Gson no se vuelva loco al serializar.
        List<Administrador> listaAdmins = new ArrayList<>();
        List<Trabajador> listaTrabajadores = new ArrayList<>();

        // instanceof comprueba de qué clase exacta es el objeto que estamos mirando
        for (Usuario usuario : listaGlobalUsuarios) {
            if (usuario instanceof Administrador) listaAdmins.add((Administrador) usuario);
            else if (usuario instanceof Trabajador) listaTrabajadores.add((Trabajador) usuario);
        }

        // Abrimos dos flujos de escritura independientes
        try (FileWriter writerAdmins = new FileWriter(RUTA_ADMINS);
             FileWriter writerTrabajadores = new FileWriter(RUTA_TRABAJADORES)) {

            // gson.toJson traduce la lista de objetos de Java a texto JSON y la escribe en el archivo
            gson.toJson(listaAdmins, writerAdmins);
            gson.toJson(listaTrabajadores, writerTrabajadores);

        } catch (IOException excepcion) {
            System.out.println("Error al guardar usuarios: " + excepcion.getMessage());
        }
    }

    public List<Usuario> cargarUsuarios() {
        List<Usuario> listaGlobalUsuarios = new ArrayList<>();
        File archivoAdmins = new File(RUTA_ADMINS);
        File archivoTrabajadores = new File(RUTA_TRABAJADORES);

        try {
            // Primero intentamos rescatar a los administradores
            if (archivoAdmins.exists()) {
                try (FileReader readerAdmins = new FileReader(archivoAdmins)) {
                    // Le decimos a Gson que lo que va a leer tiene forma de Array de Administradores
                    Administrador[] adminsArray = gson.fromJson(readerAdmins, Administrador[].class);
                    // Si había algo, lo metemos todo de golpe en la lista global
                    if (adminsArray != null) listaGlobalUsuarios.addAll(List.of(adminsArray));
                }
            }

            // Hacemos exactamente lo mismo para los trabajadores
            if (archivoTrabajadores.exists()) {
                try (FileReader readerTrabajadores = new FileReader(archivoTrabajadores)) {
                    Trabajador[] trabajadoresArray = gson.fromJson(readerTrabajadores, Trabajador[].class);
                    if (trabajadoresArray != null) listaGlobalUsuarios.addAll(List.of(trabajadoresArray));
                }
            }
        } catch (IOException excepcion) {
            System.out.println("Error al cargar usuarios: " + excepcion.getMessage());
        }

        // Devolvemos la lista final mezclada lista para ser usada por el DataSet
        return listaGlobalUsuarios;
    }
}