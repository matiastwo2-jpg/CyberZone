package cl.cyberzone.demo;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.modelo.Acumulable;
import cl.cyberzone.modelo.Cliente;
import cl.cyberzone.modelo.Sesion;
import cl.cyberzone.modelo.SesionConsola;
import cl.cyberzone.modelo.SesionGamer;
import cl.cyberzone.modelo.SesionOficina;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Demostracion por consola del modelo (sin base de datos ni interfaz grafica).
 * Sirve para mostrar herencia, polimorfismo, interfaz y validaciones mientras
 * la interfaz JavaFX no esta terminada.
 */
public class DemoModelo {

    public static void main(String[] args) {
        try {
            Cliente camila = new Cliente("11111111-1", "Camila Rojas", "911111111", "camila@correo.cl");
            Cliente diego = new Cliente("22222222-2", "Diego Munoz", "922222222", "diego@correo.cl");
            LocalDate hoy = LocalDate.now();

            // Coleccion tipada de la clase abstracta con objetos de distintos subtipos
            List<Sesion> sesiones = new ArrayList<>();
            sesiones.add(new SesionGamer("GAM-0001", camila, 5, hoy, 3, "Ultra", true));
            sesiones.add(new SesionOficina("OFI-0001", diego, 15, hoy, 1, 20, 5));
            sesiones.add(new SesionConsola("CON-0001", camila, 25, hoy, 2, "PlayStation 5", 3));

            System.out.println("=== Sesiones (polimorfismo: cada tipo calcula su costo) ===");
            int total = 0;
            for (Sesion s : sesiones) {
                System.out.println(s);
                total += s.calcularCosto();
            }
            System.out.println("Total: $" + total);

            System.out.println("\n=== Puntos de fidelidad (interfaz Acumulable) ===");
            for (Sesion s : sesiones) {
                if (s instanceof Acumulable a) {
                    System.out.println(s.getCodigo() + " -> " + a.calcularPuntos() + " puntos");
                } else {
                    System.out.println(s.getCodigo() + " -> no acumula puntos");
                }
            }

            System.out.println("\n=== Sobrecarga: costo con 10% de descuento ===");
            Sesion primera = sesiones.get(0);
            System.out.println(primera.getCodigo() + ": $" + primera.calcularCosto() + " -> $"
                    + primera.calcularCosto(10));

            System.out.println("\n=== Avance de estado ===");
            primera.avanzarEstado();
            System.out.println(primera.getCodigo() + " ahora esta: " + primera.getEstado());

        } catch (DatoInvalidoException e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }

        System.out.println("\n=== Validaciones (cada dato invalido se rechaza con un mensaje) ===");
        probar(() -> new Cliente("1234", "Ana", "911111111", "ana@correo.cl"));
        probar(() -> new Cliente("12345678-9", "Ana", "12345", "ana@correo.cl"));
        probar(() -> new Cliente("12345678-9", "   ", "911111111", "ana@correo.cl"));
        probar(() -> new SesionGamer("OFI-0002", cliente(), 5, LocalDate.now(), 2, "Alta", false));
        probar(() -> new SesionGamer("GAM-0002", cliente(), 40, LocalDate.now(), 2, "Alta", false));
        probar(() -> new SesionGamer("GAM-0002", cliente(), 5, LocalDate.now(), 2, "Baja", false));
        probar(() -> new SesionOficina("OFI-0002", cliente(), 5, LocalDate.now(), 2, 500, 0));
        probar(() -> new SesionConsola("CON-0002", cliente(), 5, LocalDate.now(), 2, "Wii", 2));
        probar(() -> new SesionConsola("CON-0002", cliente(), 5, LocalDate.now(), 20, "PlayStation 5", 2));
    }

    private static Cliente cliente() throws DatoInvalidoException {
        return new Cliente("33333333-3", "Valentina Castro", "933333333", "vale@correo.cl");
    }

    /** Ejecuta una creacion que deberia fallar y muestra el mensaje de error. */
    private static void probar(Creacion creacion) {
        try {
            creacion.crear();
            System.out.println("(se acepto, no deberia)");
        } catch (DatoInvalidoException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface Creacion {
        Object crear() throws DatoInvalidoException;
    }
}
