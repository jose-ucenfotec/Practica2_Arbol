import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("=== Simulador de Árbol B+ ===");
        int orden = leerEntero(br, "Ingrese el orden (m) del árbol (m >= 3): ");
        while (orden < 3) {
            System.out.println("El orden debe ser mayor o igual a 3.");
            orden = leerEntero(br, "Ingrese el orden (m) del árbol (m >= 3): ");
        }

        ArbolBMas arbol = new ArbolBMas(orden);
        boolean continuar = true;

        while (continuar) {
            menu();
            int opcion = leerEntero(br, "Seleccione una opción: ");

            switch (opcion) {
                case 1 -> {
                    int clave = leerEntero(br, "Ingrese la clave a insertar: ");
                    System.out.print("Ingrese el dato asociado (Enter para usar uno por defecto): ");
                    String dato = br.readLine();
                    if (dato == null || dato.isBlank()) {
                        dato = "Valor-" + clave;
                    }
                    arbol.insertar(clave, dato);
                    System.out.println("Clave " + clave + " insertada correctamente.");
                }
                case 2 -> {
                    int clave = leerEntero(br, "Ingrese la clave a buscar: ");
                    if (arbol.buscar(clave)) {
                        System.out.println("La clave " + clave + " existe. Dato: " + arbol.buscarDato(clave));
                    } else {
                        System.out.println("La clave " + clave + " no se encuentra en el árbol.");
                    }
                }
                case 3 -> {
                    int clave = leerEntero(br, "Ingrese la clave a eliminar: ");
                    if (arbol.eliminar(clave)) {
                        System.out.println("Clave " + clave + " eliminada correctamente.");
                    } else {
                        System.out.println("La clave " + clave + " no existe en el árbol.");
                    }
                }
                case 4 -> {
                    int claveInicio = leerEntero(br, "Ingrese la clave de inicio del rango: ");
                    int n = leerEntero(br, "Ingrese la cantidad de elementos a recorrer (n): ");
                    arbol.recorrerRango(claveInicio, n);
                }
                case 5 -> {
                    System.out.println("Estructura actual del árbol:");
                    arbol.imprimirArbol();
                }
                case 6 -> {
                    continuar = false;
                    System.out.println("¡Adios!");
                }
                default -> System.out.println("Opción inválida. Intente de nuevo.");
            }

            System.out.println();
        }

        br.close();
    }

    // Menú de consola sencillo e intuitivo para interactuar con el árbol B+
    private static void menu() {
        System.out.println("---------------------------------");
        System.out.println("1. Insertar clave");
        System.out.println("2. Buscar clave");
        System.out.println("3. Eliminar clave");
        System.out.println("4. Recorrer rango de elementos");
        System.out.println("5. Imprimir árbol");
        System.out.println("6. Salir");
        System.out.println("---------------------------------");
    }

    // Lectura robusta de un entero desde consola usando BufferedReader
    private static int leerEntero(BufferedReader br, String mensaje) {
        int valor;
        while (true) {
            System.out.print(mensaje);
            try {
                String entrada = br.readLine();
                valor = Integer.parseInt(entrada.trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número entero válido.");
            } catch (IOException e) {
                System.out.println("Error de lectura, intente de nuevo.");
            }
        }
        return valor;
    }
}
