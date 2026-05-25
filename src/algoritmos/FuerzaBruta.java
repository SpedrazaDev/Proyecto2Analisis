package algoritmos;

import medicion.Contador;
import modelo.Pieza;
import modelo.Rompecabezas;
import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmo de Fuerza Bruta mediante Backtracking para resolver el rompecabezas.
 *
 * Estrategia:
 *   - Coloca piezas de izquierda a derecha, fila por fila (orden lexicográfico).
 *   - En cada posición prueba cada pieza no usada (y todas sus rotaciones si aplica).
 *   - CRITERIO PARA AVANZAR: los bordes con la pieza de la izquierda (este-oeste)
 *     y con la pieza de arriba (sur-norte) deben coincidir.
 *   - PODA: si un candidato viola alguna restricción, se descarta sin recursar.
 *   - DÓNDE SE ALMACENA LA SOLUCIÓN PARCIAL: arreglo tableroActual[]
 *     que actúa como pila implícita de la recursión.
 *   - CANDIDATOS: la lista de piezas no marcadas en el arreglo usada[].
 *   - CRITERIO DE SOLUCIÓN: todas las pos están llenas Y todos los bordes calzan.
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class FuerzaBruta {

    // ── Constantes ────────────────────────────────────────────────────────
    /** Tiempo máximo de ejecución en ms antes de considerar problema intratable. */
    private static final long LIMITE_MS = 60_000L; // 60 segundos

    /** Número de líneas de código fuente que componen el algoritmo armar. */
    public static final int LINEAS_CODIGO = 68;

    // ── Atributos de instancia ─────────────────────────────────────────────
    private final int     tamano;        // int = 4 B
    private final boolean conRotacion;   // boolean = 1 B
    private final Contador contador;     // referencia = 8 B

    // Estado del backtracking (no accesibles externamente)
    private Pieza[]  solucionEncontrada; // Pieza[] = ref 8 B + n²×8 B
    private boolean  encontroSolucion;   // boolean = 1 B
    private boolean  tiempoAgotado;      // boolean = 1 B
    private long     alternativasEvaluadas; // long = 8 B
    private long     podasRealizadas;       // long = 8 B
    private long     tiempoInicioBacktrack; // long = 8 B (ms)

    // ── Constructor ────────────────────────────────────────────────────────
    /**
     * Crea una instancia del algoritmo de Fuerza Bruta.
     * @param tamano      lado N del rompecabezas N×N
     * @param conRotacion si true, prueba las 4 rotaciones de cada pieza
     */
    public FuerzaBruta(int tamano, boolean conRotacion) {
        this.tamano       = tamano;
        this.conRotacion  = conRotacion;
        this.contador     = new Contador();
    }

    // ── Método principal ──────────────────────────────────────────────────
    /**
     * Resuelve el rompecabezas con las piezas dadas.
     * @param piezasEntrada lista de piezas desordenadas
     * @return rompecabezas con la solución (completa si se encontró, parcial si no)
     */
    public Rompecabezas resolver(List<Pieza> piezasEntrada) {
        int n2 = tamano * tamano;

        // ── Inicialización ────────────────────────────────────────────────
        contador.resetear();
        encontroSolucion    = false;
        tiempoAgotado       = false;
        alternativasEvaluadas = 0L;
        podasRealizadas       = 0L;

        Pieza[]  piezas        = piezasEntrada.toArray(new Pieza[0]); // Pieza[n²]
        boolean[] usada        = new boolean[n2];                     // boolean[n²]
        Pieza[]  tableroActual = new Pieza[n2];                       // Pieza[n²] – pila implícita

        // ── Cálculo de memoria (variables declaradas, en bytes) ───────────
        // Pieza[] piezas:           8 (ref) + 12 (header arr) + n2×8 (refs)
        // boolean[] usada:          8 (ref) + 12 (header arr) + n2×1 (bools)
        // Pieza[] tableroActual:    8 (ref) + 12 (header arr) + n2×8 (refs)
        // Pieza[] solucionEncontrada: 8 + 12 + n2×8
        // long alternativasEvaluadas: 8
        // long podasRealizadas:       8
        // long tiempoInicioBacktrack: 8
        // boolean encontroSolucion:   1
        // boolean tiempoAgotado:      1
        // int tamano:                 4
        // boolean conRotacion:        1
        // Por cada frame de backtrack: fila 4B, col 4B, i 4B = 12B × profundidad máx n²
        long memoria = (8L + 12 + (long) n2 * 8) * 3 // tres Pieza[]
                + (8L + 12 + (long) n2)         // boolean[]
                + 8 + 8 + 8                     // tres longs
                + 1 + 1 + 1 + 4                 // booleans + int
                + 12L * n2;                     // frames recursivos estimados
        contador.sumarMemoria(memoria);

        // ── Ejecución del backtracking ────────────────────────────────────
        tiempoInicioBacktrack = System.currentTimeMillis();
        contador.iniciarTiempo();
        backtrack(tableroActual, usada, piezas, 0);
        contador.detenerTiempo();

        // ── Construir resultado ───────────────────────────────────────────
        Rompecabezas resultado = new Rompecabezas(tamano);
        Pieza[] fuente = encontroSolucion ? solucionEncontrada : tableroActual;
        if (fuente != null) {
            for (int i = 0; i < tamano; i++) {
                for (int j = 0; j < tamano; j++) {
                    if (fuente[i * tamano + j] != null)
                        resultado.colocarPieza(i, j, fuente[i * tamano + j]);
                }
            }
        }
        return resultado;
    }

    // ── Backtracking ──────────────────────────────────────────────────────
    /**
     * Núcleo recursivo del backtracking.
     * @param tablero arreglo lineal que almacena la solución parcial
     * @param usada   marcador de piezas ya colocadas
     * @param piezas  conjunto total de piezas del problema
     * @param pos     posición actual en el tablero (0 = esquina superior-izquierda)
     */
    private void backtrack(Pieza[] tablero, boolean[] usada,
                           Pieza[] piezas, int pos) {
        // Condición de corte global
        if (encontroSolucion || tiempoAgotado) return;
        contador.sumarComparaciones(2);

        // Verificar límite de tiempo
        if (System.currentTimeMillis() - tiempoInicioBacktrack > LIMITE_MS) {
            tiempoAgotado = true;
            contador.sumarComparacion();
            return;
        }
        contador.sumarComparacion();

        // CRITERIO DE SOLUCIÓN: todas las posiciones llenas
        if (pos == tamano * tamano) {
            contador.sumarComparacion();
            encontroSolucion    = true;
            solucionEncontrada  = tablero.clone();
            contador.sumarAsignaciones(2);
            return;
        }
        contador.sumarComparacion();

        int fila = pos / tamano;  // int – 4 B
        int col  = pos % tamano;  // int – 4 B
        contador.sumarAsignaciones(2);

        // Iterar sobre todos los CANDIDATOS (piezas no usadas)
        for (int i = 0; i < piezas.length; i++) {
            contador.sumarComparacion();
            if (usada[i]) {
                contador.sumarComparacion();
                continue; // pieza ya colocada en otra posición
            }
            contador.sumarComparacion();

            // Obtener rotaciones (1 si sin rotación, 4 si con rotación)
            Pieza[] candidatos = conRotacion
                    ? piezas[i].obtenerRotaciones()
                    : new Pieza[]{piezas[i]};
            contador.sumarAsignacion();

            for (int r = 0; r < candidatos.length; r++) {
                contador.sumarComparacion();
                Pieza candidato = candidatos[r];  // Pieza – ref 8 B
                contador.sumarAsignacion();
                alternativasEvaluadas++;

                if (esColocacionValida(tablero, fila, col, candidato)) {
                    contador.sumarComparacion();
                    // AVANZAR: colocar la pieza y recursar
                    tablero[pos] = candidato;
                    usada[i]     = true;
                    contador.sumarAsignaciones(2);

                    backtrack(tablero, usada, piezas, pos + 1);
                    contador.sumarComparacion(); // evaluación del resultado de la llamada

                    if (encontroSolucion || tiempoAgotado) return;
                    contador.sumarComparacion();

                    // RETROCEDER (undo)
                    tablero[pos] = null;
                    usada[i]     = false;
                    contador.sumarAsignaciones(2);
                } else {
                    // PODA: el candidato viola una restricción
                    podasRealizadas++;
                    contador.sumarComparacion();
                }
            }
        }
    }

    // ── Validación de colocación ──────────────────────────────────────────
    /**
     * Verifica si 'pieza' puede colocarse en (fila,col) del arreglo lineal.
     * Comprueba borde izquierdo y borde superior según las restricciones del puzzle.
     */
    private boolean esColocacionValida(Pieza[] tablero, int fila, int col, Pieza pieza) {
        // Borde izquierdo: pieza de la izquierda .este == pieza actual .oeste
        if (col > 0) {
            contador.sumarComparacion();
            Pieza izq = tablero[fila * tamano + (col - 1)]; // Pieza – ref 8 B
            contador.sumarAsignacion();
            if (izq != null) {
                contador.sumarComparacion();
                if (izq.getEste() != pieza.getOeste()) {
                    contador.sumarComparacion();
                    return false;
                }
            }
        }
        // Borde superior: pieza de arriba .sur == pieza actual .norte
        if (fila > 0) {
            contador.sumarComparacion();
            Pieza arriba = tablero[(fila - 1) * tamano + col]; // Pieza – ref 8 B
            contador.sumarAsignacion();
            if (arriba != null) {
                contador.sumarComparacion();
                if (arriba.getSur() != pieza.getNorte()) {
                    contador.sumarComparacion();
                    return false;
                }
            }
        }
        return true;
    }
    // ── Getters de métricas ────────────────────────────────────────────────
    public Contador getContador()               { return contador; }
    public long     getAlternativasEvaluadas()  { return alternativasEvaluadas; }
    public long     getPodasRealizadas()        { return podasRealizadas; }
    public boolean  isEncontroSolucion()        { return encontroSolucion; }
    public boolean  isTiempoAgotado()           { return tiempoAgotado; }

    // ── Impresión de resultados ────────────────────────────────────────────
    /**
     * Imprime en consola los resultados completos del algoritmo para esta ejecución.
     * @param variante  descripción de la variante (ej. "0-9 FIJAS", "0-15 CON ROTACIÓN")
     * @param resultado rompecabezas resultado de resolver()
     */
    public void imprimirResultados(String variante, Rompecabezas resultado) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf ("║  FUERZA BRUTA — %dx%d — %s%n", tamano, tamano, variante);
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf ("║  Rotación de piezas: %-40s║%n", conRotacion ? "SÍ" : "NO");

        if (tiempoAgotado) {
            System.out.println("║  Estado: ⏱ TIEMPO AGOTADO — solución parcial mostrada       ║");
        } else if (encontroSolucion) {
            System.out.println("║  Estado: ✓ SOLUCIÓN ENCONTRADA                               ║");
        } else {
            System.out.println("║  Estado: ✗ Sin solución (revisar instancia)                  ║");
        }

        System.out.printf ("║  Alternativas evaluadas:   %,33d ║%n", alternativasEvaluadas);
        System.out.printf ("║  Podas realizadas:         %,33d ║%n", podasRealizadas);
        System.out.printf ("║  Líneas de código fuente:  %,33d ║%n", (long) LINEAS_CODIGO);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        contador.imprimirResultados("Fuerza Bruta", tamano);
        System.out.println("\n  Rompecabezas resultado:");
        System.out.println(resultado.toString());
    }
}
