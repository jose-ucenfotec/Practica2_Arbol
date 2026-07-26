import java.util.ArrayList;

public class ArbolBMas {

    // Atributos
    private final int orden;
    private NodoArbolBMas raiz;

    // Métodos
    // Constructor
    public ArbolBMas(int orden) {
        this.orden = orden;
        raiz = new NodoArbolBMas(true);
    }

    // Inserción de una llave y su dato asociado en el árbol B+
    public void insertar(int clave, String dato) {
        // Se inserta primero de forma recursiva
        insertarRecursivo(this.raiz, clave, dato);

        // Se verifica si la raíz se desbordó
        if (this.raiz.getClaves().size() == orden) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.getHijos().add(this.raiz);
            dividirHijo(nuevaRaiz, 0);
            this.raiz = nuevaRaiz;
        }
    }

    // Inserción recursiva de una llave y su dato
    // Permite que los nodos se desborden temporalmente y los divide al regresar de la recursión
    private void insertarRecursivo(NodoArbolBMas nodo, int llave, String dato) {
        int i = nodo.getClaves().size() - 1;

        if (nodo.esHoja()) {
            while (i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            nodo.getClaves().add(i + 1, llave);
            nodo.getDatos().add(i + 1, dato);
        } else {
            while (i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            i++;
            NodoArbolBMas hijo = nodo.getHijos().get(i);

            // Llamada recursiva para insertar la llave primero en el hijo correspondiente
            insertarRecursivo(hijo, llave, dato);

            // Evaluación de desbordamiento al retornar de la recursividad
            if (hijo.getClaves().size() == orden) {
                dividirHijo(nodo, i);
            }
        }
    }

    // Dividir un nodo que está lleno
    private void dividirHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas nodoLleno = padre.getHijos().get(indice);
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(nodoLleno.esHoja());
        int mitad = orden / 2;

        if (nodoLleno.esHoja()) {
            // En nodos hoja, se mantiene la llave media en ambos lados
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Los datos se dividen de la misma forma que las claves
            nuevoNodo.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(mitad, nodoLleno.getDatos().size())));
            nodoLleno.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(0, mitad)));

            // Se preserva el enlace entre hojas
            nuevoNodo.setSiguiente(nodoLleno.getSiguiente());
            nodoLleno.setSiguiente(nuevoNodo);

            // El padre recibe como separador la primera llave del nuevo nodo
            int llaveMedia = nuevoNodo.getClaves().getFirst();
            padre.getClaves().add(indice, llaveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
        else {
            // En nodos internos, la llave media sube y se elimina del hijo
            int claveMedia = nodoLleno.getClaves().get(mitad);
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad + 1, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Mover los hijos del nodo dividido
            nuevoNodo.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(mitad + 1, nodoLleno.getHijos().size())));
            nodoLleno.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(0, mitad + 1)));

            padre.getClaves().add(indice, claveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
    }

    // Impresión del árbol como parte de la interfaz pública del árbol
    public void imprimirArbol() {
        imprimirNodo(raiz, "", true);
    }

    // Impresión recursiva privada de los nodos a partir de uno inicial
    private void imprimirNodo(NodoArbolBMas nodo, String indentacion, boolean esUltimo) {
        // Se verifica esHoja() antes de imprimir, ya que getDatos() es null en los nodos internos
        if (nodo.esHoja()) {
            System.out.println(indentacion + "+- Hoja > " + nodo.getClaves() + " | Datos: " + nodo.getDatos());
        } else {
            System.out.println(indentacion + "+- Interno > " + nodo.getClaves());
        }

        indentacion += esUltimo ? "   " : "|  ";

        // Se verifica esHoja() antes de iterar los hijos, ya que getHijos() es null en las hojas
        if (!nodo.esHoja()) {
            for (int i = 0; i < nodo.getHijos().size(); i++) {
                imprimirNodo(nodo.getHijos().get(i), indentacion, i == (nodo.getHijos().size() - 1));
            }
        }
    }

    // Búsqueda de un nodo como parte de la interfaz pública del árbol
    public boolean buscar(int llave) {
        return buscarNodo(raiz, llave);
    }

    // Búsqueda recursiva privada de un nodo a partir de uno inicial
    private boolean buscarNodo(NodoArbolBMas nodo, int llave) {
        int i = 0;
        while (i < nodo.getClaves().size() && llave > nodo.getClaves().get(i)) {
            i++;
        }
        if (i < nodo.getClaves().size() && llave == nodo.getClaves().get(i) && nodo.esHoja()) {
            return true;
        }
        if (nodo.esHoja()) {
            return false;
        } else {
            return buscarNodo(nodo.getHijos().get(i), llave);
        }
    }

    // Recupera el dato asociado a una llave, o null si la llave no existe
    public String buscarDato(int llave) {
        NodoArbolBMas nodo = raiz;
        while (!nodo.esHoja()) {
            int i = nodo.getClaves().size() - 1;
            while (i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            i++;
            nodo = nodo.getHijos().get(i);
        }
        int i = nodo.getClaves().indexOf(llave);
        return (i == -1) ? null : nodo.getDatos().get(i);
    }

    // Eliminación

    // Eliminación de una llave y su dato asociado del árbol B+
    public boolean eliminar(int clave) {
        boolean eliminado = eliminarRecursivo(raiz, clave);

        if (!eliminado) {
            return false;
        }

        // Si la raíz se quedó sin claves, sus hijos se fusionaron en uno solo
        if (!raiz.esHoja() && raiz.getClaves().isEmpty()) {
            raiz = raiz.getHijos().get(0);
        }

        return true;
    }

    // Eliminación recursiva de una llave
    // Permite que los nodos se desbalanceen temporalmente y los rebalancea al regresar de la recursión
    private boolean eliminarRecursivo(NodoArbolBMas nodo, int clave) {
        if (nodo.esHoja()) {
            int i = nodo.getClaves().indexOf(clave);
            if (i != -1) {
                nodo.getClaves().remove(i);
                nodo.getDatos().remove(i);
                return true;
            }
            return false;
        }

        int i = 0;
        while (i < nodo.getClaves().size() && clave >= nodo.getClaves().get(i)) {
            i++;
        }

        NodoArbolBMas hijo = nodo.getHijos().get(i);
        boolean encontrado = eliminarRecursivo(hijo, clave);

        // Evaluación de desbalance al retornar de la recursividad
        if (encontrado) {
            rebalancearHijo(nodo, i);
        }

        return encontrado;
    }

    // Mínimo de claves (en hojas) o hijos (en nodos internos) permitido en un nodo que no es la raíz
    private int minimoPorNodo() {
        return orden / 2;
    }

    // Verifica si un nodo quedó por debajo del mínimo permitido
    private boolean estaDesbalanceado(NodoArbolBMas nodo) {
        int minimo = minimoPorNodo();
        return nodo.esHoja() ? nodo.getClaves().size() < minimo : nodo.getHijos().size() < minimo;
    }

    // Verifica si un nodo puede prestar sin quedar por debajo del mínimo
    private boolean puedePrestar(NodoArbolBMas nodo) {
        int minimo = minimoPorNodo();
        int cantidad = nodo.esHoja() ? nodo.getClaves().size() : nodo.getHijos().size();
        return cantidad > minimo;
    }

    // Corrige el desbalance del hijo ubicado en el índice indicado dentro del padre
    private void rebalancearHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);

        if (!estaDesbalanceado(hijo)) {
            return;
        }

        boolean hayHermanoIzq = indice > 0;
        boolean hayHermanoDer = indice < padre.getHijos().size() - 1;

        // Se intenta primero un préstamo; si no es posible, se fusiona
        if (hayHermanoIzq && puedePrestar(padre.getHijos().get(indice - 1))) {
            prestar(padre, indice - 1, true);
        } else if (hayHermanoDer && puedePrestar(padre.getHijos().get(indice + 1))) {
            prestar(padre, indice, false);
        } else if (hayHermanoIzq) {
            fusionar(padre, indice - 1);
        } else if (hayHermanoDer) {
            fusionar(padre, indice);
        }
    }

    // Rotación de una llave/dato/hijo entre dos hermanos adyacentes a través del padre
    // izquierdaADerecha indica quién dona: true = dona el de la izquierda, false = dona el derecho
    private void prestar(NodoArbolBMas padre, int indiceIzquierdo, boolean izquierdaADerecha) {
        NodoArbolBMas izquierdo = padre.getHijos().get(indiceIzquierdo);
        NodoArbolBMas derecho = padre.getHijos().get(indiceIzquierdo + 1);

        if (izquierdaADerecha) {
            // El izquierdo le dona al derecho
            if (izquierdo.esHoja()) {
                int claveMovida = izquierdo.getClaves().removeLast();
                String datoMovido = izquierdo.getDatos().removeLast();
                derecho.getClaves().add(0, claveMovida);
                derecho.getDatos().add(0, datoMovido);
                padre.getClaves().set(indiceIzquierdo, derecho.getClaves().getFirst());
            } else {
                int claveSeparadora = padre.getClaves().get(indiceIzquierdo);
                derecho.getClaves().add(0, claveSeparadora);
                NodoArbolBMas hijoMovido = izquierdo.getHijos().removeLast();
                derecho.getHijos().add(0, hijoMovido);
                int nuevaClaveSeparadora = izquierdo.getClaves().removeLast();
                padre.getClaves().set(indiceIzquierdo, nuevaClaveSeparadora);
            }
        } else {
            // El derecho le dona al izquierdo
            if (izquierdo.esHoja()) {
                int claveMovida = derecho.getClaves().removeFirst();
                String datoMovido = derecho.getDatos().removeFirst();
                izquierdo.getClaves().add(claveMovida);
                izquierdo.getDatos().add(datoMovido);
                padre.getClaves().set(indiceIzquierdo, derecho.getClaves().getFirst());
            } else {
                int claveSeparadora = padre.getClaves().get(indiceIzquierdo);
                izquierdo.getClaves().add(claveSeparadora);
                NodoArbolBMas hijoMovido = derecho.getHijos().removeFirst();
                izquierdo.getHijos().add(hijoMovido);
                int nuevaClaveSeparadora = derecho.getClaves().removeFirst();
                padre.getClaves().set(indiceIzquierdo, nuevaClaveSeparadora);
            }
        }
    }

    // Fusiona el hijo en indiceIzquierdo con el hijo en indiceIzquierdo + 1
    private void fusionar(NodoArbolBMas padre, int indiceIzquierdo) {
        NodoArbolBMas izquierdo = padre.getHijos().get(indiceIzquierdo);
        NodoArbolBMas derecho = padre.getHijos().get(indiceIzquierdo + 1);

        if (izquierdo.esHoja()) {
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getDatos().addAll(derecho.getDatos());
            izquierdo.setSiguiente(derecho.getSiguiente());
        } else {
            // La clave separadora del padre baja para unir ambos conjuntos de claves
            izquierdo.getClaves().add(padre.getClaves().get(indiceIzquierdo));
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getHijos().addAll(derecho.getHijos());
        }

        padre.getClaves().remove(indiceIzquierdo);
        padre.getHijos().remove(indiceIzquierdo + 1);
    }

    // Recorrido por rango
    // Busca la primera llave mayor o igual a claveInicio e imprime los siguientes n elementos
    public void recorrerRango(int claveInicio, int n) {
        // Descenso hasta la hoja donde debería ubicarse claveInicio
        NodoArbolBMas nodo = raiz;
        while (!nodo.esHoja()) {
            int i = 0;
            while (i < nodo.getClaves().size() && claveInicio >= nodo.getClaves().get(i)) {
                i++;
            }
            nodo = nodo.getHijos().get(i);
        }

        // Se ubica el primer índice dentro de la hoja cuya llave es mayor o igual a claveInicio
        int i = 0;
        while (i < nodo.getClaves().size() && nodo.getClaves().get(i) < claveInicio) {
            i++;
        }

        System.out.println("Recorrido de " + n + " elemento(s) a partir de la clave " + claveInicio + ":");

        int contados = 0;
        while (nodo != null && contados < n) {
            if (i >= nodo.getClaves().size()) {
                nodo = nodo.getSiguiente();
                i = 0;
                continue;
            }

            System.out.println("  Clave: " + nodo.getClaves().get(i) + " -> Dato: " + nodo.getDatos().get(i));
            i++;
            contados++;
        }

        if (contados == 0) {
            System.out.println("  No se encontraron elementos a partir de la clave indicada.");
        } else if (contados < n) {
            System.out.println("  (Se llegó al final del árbol; se listaron " + contados + " de " + n + " elementos solicitados)");
        }
    }
}
