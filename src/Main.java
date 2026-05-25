import algoritmos.FuerzaBruta;
import algoritmos.Genetico;
import generador.GeneradorPiezas;
import modelo.Pieza;
import modelo.Rompecabezas;
import java.util.ArrayList;
import java.util.List;

/**
 * Punto de entrada del proyecto.
 *
 * Ejecuta automáticamente (sin entrada del usuario) todos los escenarios:
 *   1. Piezas FIJAS para 2×2 (sin rotación) — FB y GA — rangos 0-9 y 0-15.
 *   2. Piezas ALEATORIAS (sin rotación) para todos los tamaños — FB y GA.
 *   3. Piezas ROTATORIAS (solo FB) para tamaños tractables.
 *
 * Los algoritmos reciben EXACTAMENTE las mismas piezas por escenario.
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class Main {

    // ── Configuración de tamaños (tabla del enunciado) ─────────────────────
    static final int[] TAMANOS     = {2, 3, 4, 5, 6, 10, 15};
    static final int[] POB_INICIAL = {2, 3, 4, 5, 6, 10, 15};  // tam. población
    static final int[] NUM_HIJOS   = {4, 6, 8, 10, 12, 20, 30}; // hijos por gen.

    /** Tamaño máximo para Fuerza Bruta SIN rotación (> 5 es intratable en tiempo razonable). */
    static final int MAX_FB_SIN_ROT = 5;
    /** Tamaño máximo para Fuerza Bruta CON rotación (el espacio de búsqueda crece mucho). */
    static final int MAX_FB_CON_ROT = 4;

    // ── Main ──────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        encabezado("PROYECTO 2 — ANÁLISIS DE ALGORITMOS",
                "Fuerza Bruta (Backtracking)  vs.  Algoritmo Genético",
                "Prof. Ana Lorena Valerio Solís");

        // ══════════════════════════════════════════════════════════════════
        // BLOQUE 1: Piezas FIJAS 2×2
        // ══════════════════════════════════════════════════════════════════
        separador("BLOQUE 1 — PIEZAS FIJAS 2×2 (hardcoded)");

        for (int maxVal : new int[]{9, 15}) {
            String variante = "0-" + maxVal + " FIJAS";
            titulo("2×2 — " + variante);

            List<Pieza> piezasFijas = GeneradorPiezas.obtenerPiezasFijas2x2(maxVal);
            GeneradorPiezas.imprimirPiezas(piezasFijas,
                    "Piezas fijas 2×2 (rango 0-" + maxVal + ")");

            // — Fuerza Bruta —
            FuerzaBruta fb = new FuerzaBruta(2, false);
            Rompecabezas rFB = fb.resolver(new ArrayList<>(piezasFijas));
            fb.imprimirResultados(variante, rFB);

            // — Algoritmo Genético —
            Genetico ga = new Genetico(2, POB_INICIAL[0], NUM_HIJOS[0]);
            Rompecabezas rGA = ga.resolver(new ArrayList<>(piezasFijas));
            ga.imprimirResultados(variante, rGA);
        }

        // ══════════════════════════════════════════════════════════════════
        // BLOQUE 2: Piezas ALEATORIAS — sin rotación — todos los tamaños
        // ══════════════════════════════════════════════════════════════════
        separador("BLOQUE 2 — PIEZAS ALEATORIAS SIN ROTACIÓN");

        for (int maxVal : new int[]{9, 15}) {
            System.out.printf("%n  ▶ Rango: 0-%d%n", maxVal);

            for (int t = 0; t < TAMANOS.length; t++) {
                int n = TAMANOS[t];

                // Para 2×2 usamos siempre las piezas FIJAS según el enunciado
                List<Pieza> piezas;
                String tipoPiezas;
                if (n == 2) {
                    piezas = GeneradorPiezas.obtenerPiezasFijas2x2(maxVal);
                    tipoPiezas = "FIJAS";
                } else {
                    piezas = GeneradorPiezas.generarPiezasAleatorias(n, maxVal);
                    tipoPiezas = "ALEATORIAS";
                }

                String variante = "0-" + maxVal + " " + tipoPiezas;
                titulo(n + "×" + n + " — " + variante);
                GeneradorPiezas.imprimirPiezas(piezas,
                        "Piezas " + n + "×" + n + " (0-" + maxVal + ")");

                // — Fuerza Bruta (solo tamaños tractables) —
                if (n <= MAX_FB_SIN_ROT) {
                    FuerzaBruta fb = new FuerzaBruta(n, false);
                    Rompecabezas rFB = fb.resolver(new ArrayList<>(piezas));
                    fb.imprimirResultados(variante, rFB);
                } else {
                    System.out.printf("%n  ⚠  Fuerza Bruta %d×%d: intratable (>%d×%d). Se omite.%n",
                            n, n, MAX_FB_SIN_ROT, MAX_FB_SIN_ROT);
                }

                // — Algoritmo Genético (todos los tamaños) —
                Genetico ga = new Genetico(n, POB_INICIAL[t], NUM_HIJOS[t]);
                Rompecabezas rGA = ga.resolver(new ArrayList<>(piezas));
                ga.imprimirResultados(variante, rGA);
            }
        }

        // ══════════════════════════════════════════════════════════════════
        // BLOQUE 3: Piezas ROTATORIAS — solo Fuerza Bruta
        // ══════════════════════════════════════════════════════════════════
        separador("BLOQUE 3 — PIEZAS CON ROTACIÓN (solo Fuerza Bruta)");

        for (int maxVal : new int[]{9, 15}) {
            System.out.printf("%n  ▶ Rango: 0-%d  (piezas pueden girar 0°/90°/180°/270°)%n", maxVal);

            for (int t = 0; t < TAMANOS.length; t++) {
                int n = TAMANOS[t];

                if (n > MAX_FB_CON_ROT) {
                    System.out.printf("  ⚠  FB Rotatorio %d×%d: intratable (>%d×%d). Se omite.%n",
                            n, n, MAX_FB_CON_ROT, MAX_FB_CON_ROT);
                    continue;
                }

                List<Pieza> piezas;
                String tipoPiezas;
                if (n == 2) {
                    piezas = GeneradorPiezas.obtenerPiezasFijas2x2(maxVal);
                    tipoPiezas = "FIJAS";
                } else {
                    piezas = GeneradorPiezas.generarPiezasAleatorias(n, maxVal);
                    tipoPiezas = "ALEATORIAS";
                }

                String variante = "0-" + maxVal + " " + tipoPiezas + " CON ROTACIÓN";
                titulo(n + "×" + n + " — " + variante);
                GeneradorPiezas.imprimirPiezas(piezas,
                        "Piezas " + n + "×" + n + " rotatorias (0-" + maxVal + ")");

                FuerzaBruta fb = new FuerzaBruta(n, true);
                Rompecabezas rFB = fb.resolver(new ArrayList<>(piezas));
                fb.imprimirResultados(variante, rFB);
            }
        }

        // ══════════════════════════════════════════════════════════════════
        encabezado("FIN DE EJECUCIÓN", "Todos los resultados han sido generados.", "");
    }

    // ── Utilidades de impresión ───────────────────────────────────────────
    private static void encabezado(String l1, String l2, String l3) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf ("║  %-60s║%n", l1);
        if (!l2.isEmpty()) System.out.printf("║  %-60s║%n", l2);
        if (!l3.isEmpty()) System.out.printf("║  %-60s║%n", l3);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    private static void separador(String titulo) {
        System.out.println();
        System.out.println("════════════════════════════════════════════════════════════════");
        System.out.println("  " + titulo);
        System.out.println("════════════════════════════════════════════════════════════════");
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("  ── " + texto + " ──────────────────────────────────");
    }
}
