package medicion;

/**
 * Clase que acumula las métricas empíricas de los algoritmos:
 * asignaciones, comparaciones, tiempo y memoria (contada manualmente en bytes).
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 * Autor: Equipo Proyecto 2
 */
public class Contador {

    // ── Variables de medición ──────────────────────────────────────────────
    private long asignaciones;
    private long comparaciones;
    private long memoriaBytesTotal;
    private long tiempoInicio;
    private long tiempoFin;

    // ── Constructor ────────────────────────────────────────────────────────
    /**
     * Crea un Contador limpio, listo para iniciar una nueva medición.
     */
    public Contador() {
        resetear();
    }

    // ── Control de tiempo ─────────────────────────────────────────────────
    /** Registra el instante de inicio de la ejecución del algoritmo. */
    public void iniciarTiempo() {
        tiempoInicio = System.nanoTime();
    }

    /** Registra el instante de fin de la ejecución del algoritmo. */
    public void detenerTiempo() {
        tiempoFin = System.nanoTime();
    }

    // ── Conteo de operaciones ─────────────────────────────────────────────
    /** Suma una asignación al acumulado. */
    public void sumarAsignacion() {
        asignaciones++;
    }

    /** Suma n asignaciones al acumulado. */
    public void sumarAsignaciones(int n) {
        asignaciones += n;
    }

    /** Suma una comparación al acumulado. */
    public void sumarComparacion() {
        comparaciones++;
    }

    /** Suma n comparaciones al acumulado. */
    public void sumarComparaciones(int n) {
        comparaciones += n;
    }

    /** Agrega bytes al total de memoria consumida. */
    public void sumarMemoria(long bytes) {
        memoriaBytesTotal += bytes;
    }

    /** Reinicia todos los contadores a cero. */
    public void resetear() {
        asignaciones     = 0;
        comparaciones    = 0;
        memoriaBytesTotal = 0;
        tiempoInicio     = 0;
        tiempoFin        = 0;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public long getAsignaciones()    { return asignaciones; }
    public long getComparaciones()   { return comparaciones; }
    /** Líneas ejecutadas = asignaciones + comparaciones. */
    public long getLineasEjecutadas() { return asignaciones + comparaciones; }
    public long getMemoriaBytesTotal() { return memoriaBytesTotal; }

    /** Retorna el tiempo de ejecución en milisegundos con 3 decimales. */
    public double getTiempoMs() {
        return (tiempoFin - tiempoInicio) / 1_000_000.0;
    }

    // ── Impresión de resultados ────────────────────────────────────────────
    /**
     * Imprime en consola la tabla de medición empírica del algoritmo.
     * @param nombreAlgoritmo nombre legible del algoritmo medido
     * @param tamano          lado del rompecabezas (NxN)
     */
    public void imprimirResultados(String nombreAlgoritmo, int tamano) {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────────────────────────┐");
        System.out.printf ("  │  MEDICIÓN EMPÍRICA: %-31s│%n", nombreAlgoritmo + " " + tamano + "x" + tamano);
        System.out.println("  ├──────────────────────────────────┬──────────────────┤");
        System.out.printf ("  │  Asignaciones                    │ %,16d │%n", asignaciones);
        System.out.printf ("  │  Comparaciones                   │ %,16d │%n", comparaciones);
        System.out.printf ("  │  Líneas ejecutadas (A+C)         │ %,16d │%n", getLineasEjecutadas());
        System.out.printf ("  │  Tiempo de ejecución             │ %13.3f ms │%n", getTiempoMs());
        System.out.printf ("  │  Memoria consumida               │ %,13d B │%n", memoriaBytesTotal);
        System.out.println("  └──────────────────────────────────┴──────────────────┘");
    }
}
