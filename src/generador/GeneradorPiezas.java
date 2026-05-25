package generador;

import modelo.Pieza;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Genera los conjuntos de piezas para el rompecabezas.
 *
 * Estrategia de generación con solución garantizada:
 *   1. Se construye el tablero solución asignando valores a bordes internos compartidos.
 *   2. Se extraen las piezas ya creadas.
 *   3. Se desordenan (shuffle) para entregar la instancia del problema.
 *
 * Los bordes EXTERNOS (perímetro del puzzle) reciben valores libres aleatorios.
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class GeneradorPiezas {

    // Semilla fija para que los mismos ejemplares sean reproducibles entre ejecuciones.
    // Cambiando la semilla se obtienen instancias distintas.
    private static final long SEMILLA = 2026L;

    // ── Generación aleatoria ──────────────────────────────────────────────
    /**
     * Genera n*n piezas para un rompecabezas tamano×tamano garantizando
     * que existe al menos una solución.
     *
     * @param tamano   número de filas/columnas del rompecabezas (ej. 3 para 3×3)
     * @param maxValor valor máximo de los bordes (9 → rango 0-9; 15 → rango 0-15)
     * @return lista desordenada de piezas lista para el algoritmo
     */
    public static List<Pieza> generarPiezasAleatorias(int tamano, int maxValor) {
        Random rng = new Random(SEMILLA + tamano * 100L + maxValor);

        // Matrices de valores de borde para cada celda [fila][col]
        int[][] norte = new int[tamano][tamano];
        int[][] este  = new int[tamano][tamano];
        int[][] sur   = new int[tamano][tamano];
        int[][] oeste = new int[tamano][tamano];

        // ── Bordes internos horizontales: pieza[r][c].este == pieza[r][c+1].oeste ──
        for (int r = 0; r < tamano; r++) {
            for (int c = 0; c < tamano - 1; c++) {
                int v = rng.nextInt(maxValor + 1);
                este[r][c]    = v;
                oeste[r][c+1] = v;
            }
        }

        // ── Bordes internos verticales: pieza[r][c].sur == pieza[r+1][c].norte ──
        for (int r = 0; r < tamano - 1; r++) {
            for (int c = 0; c < tamano; c++) {
                int v = rng.nextInt(maxValor + 1);
                sur[r][c]     = v;
                norte[r+1][c] = v;
            }
        }

        // ── Bordes externos (libres) ──────────────────────────────────────
        for (int c = 0; c < tamano; c++) {
            norte[0][c]          = rng.nextInt(maxValor + 1); // primera fila, norte
            sur[tamano-1][c]     = rng.nextInt(maxValor + 1); // última fila, sur
        }
        for (int r = 0; r < tamano; r++) {
            oeste[r][0]          = rng.nextInt(maxValor + 1); // primera col, oeste
            este[r][tamano-1]    = rng.nextInt(maxValor + 1); // última col, este
        }

        // ── Crear objetos Pieza ───────────────────────────────────────────
        List<Pieza> piezas = new ArrayList<>();
        for (int r = 0; r < tamano; r++) {
            for (int c = 0; c < tamano; c++) {
                Pieza p = new Pieza(norte[r][c], este[r][c], sur[r][c], oeste[r][c]);
                p.setIdOriginal(r * tamano + c);
                piezas.add(p);
            }
        }

        // ── Desordenar las piezas (el algoritmo las recibirá mezcladas) ───
        Collections.shuffle(piezas, new Random(SEMILLA + tamano * 100L + maxValor + 1));
        return piezas;
    }

    // ── Piezas fijas para 2×2 ─────────────────────────────────────────────
    /**
     * Retorna las 4 piezas FIJAS para el rompecabezas 2×2, quemadas en código.
     * Se garantiza manualmente que estas piezas tienen solución.
     *
     * Solución para 0-9:
     *   [N:1 E:3 S:7 O:6]  |  [N:9 E:4 S:5 O:3]
     *   [N:7 E:2 S:8 O:0]  |  [N:5 E:9 S:3 O:2]
     *   Bordes internos calzan: (0,0).E=3=(0,1).O  (0,0).S=7=(1,0).N
     *                           (0,1).S=5=(1,1).N  (1,0).E=2=(1,1).O
     *
     * @param maxValor 9 ó 15 (elige el conjunto de piezas fijas correspondiente)
     */
    public static List<Pieza> obtenerPiezasFijas2x2(int maxValor) {
        List<Pieza> piezas = new ArrayList<>();

        if (maxValor == 9) {
            // Piezas con valores 0-9
            piezas.add(new Pieza(1, 3, 7, 6));  // posición solución (0,0)
            piezas.add(new Pieza(9, 4, 5, 3));  // posición solución (0,1)
            piezas.add(new Pieza(7, 2, 8, 0));  // posición solución (1,0)
            piezas.add(new Pieza(5, 9, 3, 2));  // posición solución (1,1)
        } else {
            // Piezas con valores 0-15
            // Solución: bordes internos: (0,0).E=11=(0,1).O  (0,0).S=13=(1,0).N
            //                            (0,1).S=9=(1,1).N   (1,0).E=4=(1,1).O
            piezas.add(new Pieza(2,  11, 13,  7));  // posición (0,0)
            piezas.add(new Pieza(15,  6,  9, 11));  // posición (0,1)
            piezas.add(new Pieza(13,  4, 12,  0));  // posición (1,0)
            piezas.add(new Pieza(9,  14,  5,  4));  // posición (1,1)
        }

        for (int i = 0; i < piezas.size(); i++)
            piezas.get(i).setIdOriginal(i);

        // Desordenar para que el algoritmo no las reciba en orden solución
        Collections.shuffle(piezas, new Random(42L + maxValor));
        return piezas;
    }

    // ── Impresión ─────────────────────────────────────────────────────────
    /**
     * Imprime la lista de piezas generadas con su índice.
     * @param piezas lista de piezas a imprimir
     * @param titulo encabezado descriptivo
     */
    public static void imprimirPiezas(List<Pieza> piezas, String titulo) {
        System.out.println();
        System.out.println("  ┌─ " + titulo + " ─────────────────────────────");
        System.out.printf("  │  Total de piezas: %d%n", piezas.size());
        System.out.println("  │  Formato: [N:norte E:este S:sur O:oeste]");
        System.out.println("  ├─────────────────────────────────────────────");
        for (int i = 0; i < piezas.size(); i++) {
            System.out.printf("  │  Pieza %3d: %s%n", i + 1, piezas.get(i));
        }
        System.out.println("  └─────────────────────────────────────────────");
    }
}
