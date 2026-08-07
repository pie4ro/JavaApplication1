package javaapplication1;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Scanner;

public class Tienda {
    private static int monedas = 0;
    
    // Estados de compra y equipo
    private static boolean pelucaComprada = false;
    private static boolean pelucaEquipada = false;
    
    private static boolean ojosComprados = false;
    private static boolean ojosEquipados = false;
    
    private static boolean trajeComprado = false;
    private static boolean trajeEquipado = false;

    private static final String ARCHIVO_GUARDADO = "partida_guardada.txt";

    // Bloque estático para cargar los datos automáticamente al iniciar el juego
    static {
        cargarPartida();
    }

    public static int getMonedas() {
        return monedas;
    }

    public static void agregarMonedas(int cantidad) {
        monedas += cantidad;
        guardarPartida(); // Guarda cada vez que sumes monedas
    }

    public static boolean isPelucaComprada() { return pelucaComprada; }
    public static boolean isPelucaEquipada() { return pelucaEquipada; }
    public static void comprarPeluca() {
        if (!pelucaComprada && monedas >= 50) {
            monedas -= 50;
            pelucaComprada = true;
            pelucaEquipada = true;
            guardarPartida();
        } else if (pelucaComprada) {
            pelucaEquipada = !pelucaEquipada;
            guardarPartida();
        }
    }

    public static boolean isOjosComprados() { return ojosComprados; }
    public static boolean isOjosEquipados() { return ojosEquipados; }
    public static void comprarOjos() {
        if (!ojosComprados && monedas >= 30) {
            monedas -= 30;
            ojosComprados = true;
            ojosEquipados = true;
            guardarPartida();
        } else if (ojosComprados) {
            ojosEquipados = !ojosEquipados;
            guardarPartida();
        }
    }

    public static boolean isTrajeComprado() { return trajeComprado; }
    public static boolean isTrajeEquipado() { return trajeEquipado; }
    public static void comprarTraje() {
        if (!trajeComprado && monedas >= 100) {
            monedas -= 100;
            trajeComprado = true;
            trajeEquipado = true;
            guardarPartida();
        } else if (trajeComprado) {
            trajeEquipado = !trajeEquipado;
            guardarPartida();
        }
    }

    // --- SISTEMA DE PERSISTENCIA (GUARDAR EN ARCHIVO) ---
    private static void guardarPartida() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_GUARDADO))) {
            pw.println(monedas);
            pw.println(pelucaComprada);
            pw.println(pelucaEquipada);
            pw.println(ojosComprados);
            pw.println(ojosEquipados);
            pw.println(trajeComprado);
            pw.println(trajeEquipado);
        } catch (Exception e) {
            System.out.println("Error al guardar la partida: " + e.getMessage());
        }
    }

    private static void cargarPartida() {
        File archivo = new File(ARCHIVO_GUARDADO);
        if (!archivo.exists()) return; // Si no existe aún, se queda con los valores por defecto

        try (Scanner scanner = new Scanner(archivo)) {
            if (scanner.hasNextInt()) monedas = scanner.nextInt();
            if (scanner.hasNextBoolean()) pelucaComprada = scanner.nextBoolean();
            if (scanner.hasNextBoolean()) pelucaEquipada = scanner.nextBoolean();
            if (scanner.hasNextBoolean()) ojosComprados = scanner.nextBoolean();
            if (scanner.hasNextBoolean()) ojosEquipados = scanner.nextBoolean();
            if (scanner.hasNextBoolean()) trajeComprado = scanner.nextBoolean();
            if (scanner.hasNextBoolean()) trajeEquipado = scanner.nextBoolean();
        } catch (Exception e) {
            System.out.println("Error al cargar la partida: " + e.getMessage());
        }
    }
}