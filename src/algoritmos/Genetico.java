package algoritmos;

import medicion.Contador;
import modelo.Pieza;
import modelo.Rompecabezas;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Algoritmo Genético para resolver el rompecabezas.
 *
 * Representación:
 *   CROMOSOMA = Pieza[] de longitud n², que es una permutación de todas las piezas.
 *   El índice k = fila*tamano+col mapea a la posición (fila,col) del tablero.
 *   GEN = una Pieza (sus cuatro valores son los alelos).
 *
 * Proceso:
 *   1. Población inicial aleatoria (permutaciones distintas).
 *   2. Evaluación con función de aptitud (bordes que calzan).
 *   3. Por cada generación:
 *        a. Cruce OX (Order Crossover) de pares → hijos válidos.
 *        b. Mutación si hay duplicados en hijos.
 *        c. Reemplazo: sobreviven los tamPoblacion más aptos entre padres+hijos.
 *   4. Se realizan 10 generaciones y se muestran los 3 mejores al final.
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class Genetico {

    /** Número de líneas de código fuente que componen el algoritmo armar. */
    public static final int LINEAS_CODIGO = 115;

    private static final int NUM_GENERACIONES = 10;

    // ── Atributos ──────────────────────────────────────────────────────────
    private final int    tamano;         // int = 4 B
    private final int    n2;             // int = 4 B  (tamano²)
    private final int    tamPoblacion;   // int = 4 B
    private final int    numHijos;       // int = 4 B
    private final Contador contador;     // ref = 8 B
    private final Random rng;            // ref = 8 B

    // Estado mutable por ejecución
    private List<Pieza[]> poblacion;     // List<Pieza[]> – ref
    private int[]         aptitudes;     // int[] – ref

    // ── Constructor ────────────────────────────────────────────────────────
    /**
     * Crea el algoritmo genético para un puzzle de tamano×tamano.
     * @param tamano      lado del puzzle
     * @param tamPoblacion tamaño de la población (según tabla del enunciado)
     * @param numHijos    cantidad de hijos por generación (según tabla)
     */
    public Genetico(int tamano, int tamPoblacion, int numHijos) {
        this.tamano      = tamano;
        this.n2          = tamano * tamano;
        this.tamPoblacion = tamPoblacion;
        this.numHijos    = numHijos;
        this.contador    = new Contador();
        this.rng         = new Random(2026L + tamano);
    }

    // ── Método principal ──────────────────────────────────────────────────
    /**
     * Ejecuta el algoritmo genético y retorna el mejor rompecabezas encontrado.
     * @param piezasEntrada lista de piezas del problema
     */
    public Rompecabezas resolver(List<Pieza> piezasEntrada) {
        contador.resetear();

        Pieza[] piezas = piezasEntrada.toArray(new Pieza[0]); // Pieza[n²]

        // ── Cálculo de memoria ────────────────────────────────────────────
        // piezas Pieza[]:            8 + 12 + n2×8
        // población List: tamPoblacion cromosomas × (8 + 12 + n2×8)
        // aptitudes int[]:           8 + 12 + tamPoblacion×4
        // hijos List (temp):         numHijos × (8 + 12 + n2×8)
        // Variables locales/frame:   ~60 B
        long memoria = (8L + 12 + (long) n2 * 8)                          // piezas[]
                + (long) (tamPoblacion + numHijos) * (8L + 12 + (long) n2 * 8) // población + hijos
                + (8L + 12 + (long) tamPoblacion * 4)                 // aptitudes[]
                + 4 * 4 + 8 * 2 + 60;                                // ints, refs, frame
        contador.sumarMemoria(memoria);

        // ── Inicializar población ──────────────────────────────────────────
        poblacion = inicializarPoblacion(piezas);
        contador.sumarAsignacion();
        aptitudes = new int[tamPoblacion];
        contador.sumarAsignacion();
        evaluarYOrdenar();

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf ("║  ALGORITMO GENÉTICO — %dx%d  Pob=%d  Hijos=%d%n",
                tamano, tamano, tamPoblacion, numHijos);
        System.out.println("╠══════════════════════════════════════════════════════════════╣");

        Pieza[] mejorGlobal   = null;     // Pieza[] – ref
        int     mejorAptitud  = -1;       // int = 4 B

        contador.iniciarTiempo();

        // ── 10 Generaciones ───────────────────────────────────────────────
        for (int gen = 1; gen <= NUM_GENERACIONES; gen++) {
            contador.sumarComparacion();
            System.out.printf("%n  ═══ Generación %d / %d ═══%n", gen, NUM_GENERACIONES);

            List<Pieza[]> hijos = new ArrayList<>(); // List – ref
            contador.sumarAsignacion();

            // a) Cruce: generar numHijos hijos
            int cruzaIdx = 0; // int = 4 B
            contador.sumarAsignacion();
            while (hijos.size() < numHijos) {
                contador.sumarComparacion();
                int i1 = cruzaIdx % poblacion.size();                          // int = 4 B
                int i2 = (cruzaIdx + 1) % poblacion.size();                    // int = 4 B
                if (i1 == i2) { cruzaIdx++; contador.sumarAsignacion(); continue; }
                contador.sumarComparaciones(2);
                contador.sumarAsignaciones(2);

                Pieza[] p1 = poblacion.get(i1); // Pieza[] – ref
                Pieza[] p2 = poblacion.get(i2); // Pieza[] – ref
                contador.sumarAsignaciones(2);

                System.out.printf("  Cruce %d:%n", (cruzaIdx / 2) + 1);
                Pieza[][] hijosNuevos = cruzarOX(p1, p2);
                contador.sumarAsignacion();

                hijos.add(hijosNuevos[0]);
                if (hijos.size() < numHijos) hijos.add(hijosNuevos[1]);
                contador.sumarAsignaciones(2);
                cruzaIdx += 2;
                contador.sumarAsignacion();
            }

            // b) Mutación en hijos duplicados
            aplicarMutacion(hijos);

            // c) Reemplazo: mejores tamPoblacion entre (población + hijos)
            List<Pieza[]> todos = new ArrayList<>(poblacion);
            todos.addAll(hijos);
            contador.sumarAsignacion();

            int[] todasApt = new int[todos.size()]; // int[] = 8 + 12 + todos.size()×4
            contador.sumarAsignacion();
            for (int i = 0; i < todos.size(); i++) {
                contador.sumarComparacion();
                todasApt[i] = calcularAptitud(todos.get(i));
                contador.sumarAsignacion();
            }

            // Ordenar índices por aptitud desc
            Integer[] idx = new Integer[todos.size()]; // Integer[]
            for (int i = 0; i < idx.length; i++) idx[i] = i;
            final int[] aptRef = todasApt;
            Arrays.sort(idx, (a, b) -> aptRef[b] - aptRef[a]);

            poblacion.clear();
            for (int i = 0; i < tamPoblacion && i < idx.length; i++) {
                contador.sumarComparacion();
                poblacion.add(todos.get(idx[i]));
                contador.sumarAsignacion();
            }
            evaluarYOrdenar();

            // Imprimir los 3 mejores de esta generación
            System.out.printf("  Mejores 3 de generación %d:%n", gen);
            for (int i = 0; i < Math.min(3, poblacion.size()); i++) {
                System.out.printf("    #%d  Aptitud: %d / %d%n",
                        i + 1, aptitudes[i], 2 * tamano * (tamano - 1));
            }

            // Actualizar mejor global
            if (aptitudes[0] > mejorAptitud) {
                contador.sumarComparacion();
                mejorAptitud = aptitudes[0];
                mejorGlobal  = poblacion.get(0).clone();
                contador.sumarAsignaciones(2);
            }
        }

        contador.detenerTiempo();

        // ── Imprimir top 3 final ──────────────────────────────────────────
        System.out.println();
        System.out.println("  ╔── TOP 3 FINAL (después de 10 generaciones) ─────────────╗");
        for (int i = 0; i < Math.min(3, poblacion.size()); i++) {
            System.out.printf("  ║  #%d  Aptitud: %d / %d%n",
                    i + 1, aptitudes[i], 2 * tamano * (tamano - 1));
            Rompecabezas rTop = construirRompecabezas(poblacion.get(i));
            System.out.println(rTop.toString());
        }
        System.out.println("  ╚─────────────────────────────────────────────────────────╝");

        // ── Construir resultado con el mejor cromosoma global ─────────────
        return mejorGlobal != null
                ? construirRompecabezas(mejorGlobal)
                : new Rompecabezas(tamano);
    }

    // ── Población inicial ─────────────────────────────────────────────────
    /**
     * Genera tamPoblacion permutaciones distintas de las piezas.
     * Garantiza que no existan individuos repetidos en la población inicial.
     */
    private List<Pieza[]> inicializarPoblacion(Pieza[] piezas) {
        List<Pieza[]> pop   = new ArrayList<>();  // List – ref
        List<String>  claves = new ArrayList<>(); // control de duplicados
        int intentos = 0;                         // int = 4 B
        contador.sumarAsignaciones(3);

        while (pop.size() < tamPoblacion && intentos < tamPoblacion * 200) {
            contador.sumarComparacion();
            Pieza[] cromosoma = piezas.clone(); // Pieza[] – shallow copy
            contador.sumarAsignacion();

            // Fisher-Yates shuffle
            for (int i = cromosoma.length - 1; i > 0; i--) {
                contador.sumarComparacion();
                int j    = rng.nextInt(i + 1); // int = 4 B
                Pieza tmp = cromosoma[i];       // Pieza – ref
                contador.sumarAsignaciones(2);
                cromosoma[i] = cromosoma[j];
                cromosoma[j] = tmp;
                contador.sumarAsignaciones(2);
            }

            String clave = claveCromosoma(cromosoma); // String – ref
            contador.sumarAsignacion();
            if (!claves.contains(clave)) {
                contador.sumarComparacion();
                pop.add(cromosoma);
                claves.add(clave);
                contador.sumarAsignaciones(2);
            }
            intentos++;
            contador.sumarAsignacion();
        }
        return pop;
    }

    // ── Función de aptitud ────────────────────────────────────────────────
    /**
     * Evalúa el cromosoma contando cuántos bordes internos calzan.
     * Máximo posible = 2 × N × (N-1).
     */
    private int calcularAptitud(Pieza[] cromosoma) {
        int bordes = 0; // int = 4 B
        contador.sumarAsignacion();
        for (int r = 0; r < tamano; r++) {
            for (int c = 0; c < tamano; c++) {
                contador.sumarComparaciones(2);
                int k = r * tamano + c; // int = 4 B
                contador.sumarAsignacion();
                // Borde derecho
                if (c + 1 < tamano) {
                    contador.sumarComparacion();
                    if (cromosoma[k].getEste() == cromosoma[k + 1].getOeste()) {
                        contador.sumarComparacion();
                        bordes++;
                        contador.sumarAsignacion();
                    }
                }
                // Borde inferior
                if (r + 1 < tamano) {
                    contador.sumarComparacion();
                    if (cromosoma[k].getSur() == cromosoma[k + tamano].getNorte()) {
                        contador.sumarComparacion();
                        bordes++;
                        contador.sumarAsignacion();
                    }
                }
            }
        }
        return bordes;
    }

    /** Evalúa y ordena la población actual por aptitud descendente. */
    private void evaluarYOrdenar() {
        aptitudes = new int[poblacion.size()];
        for (int i = 0; i < poblacion.size(); i++) {
            aptitudes[i] = calcularAptitud(poblacion.get(i));
        }
        // Ordenar por aptitud desc usando índices
        Integer[] idx = new Integer[poblacion.size()];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        final int[] ap = aptitudes.clone();
        Arrays.sort(idx, (a, b) -> ap[b] - ap[a]);
        List<Pieza[]> sorted = new ArrayList<>();
        int[] sortedAp = new int[aptitudes.length];
        for (int i = 0; i < idx.length; i++) {
            sorted.add(poblacion.get(idx[i]));
            sortedAp[i] = ap[idx[i]];
        }
        poblacion = sorted;
        aptitudes = sortedAp;
    }

    // ── Cruce OX (Order Crossover) ────────────────────────────────────────
    /**
     * Genera dos hijos válidos mediante Order Crossover (OX).
     *
     * Procedimiento OX:
     *   1. Elegir un segmento aleatorio [p1..p2] de padre1.
     *   2. Copiar ese segmento al hijo en las mismas posiciones.
     *   3. Llenar el resto del hijo con las piezas de padre2 en orden,
     *      empezando desde (p2+1)%n, saltando las ya copiadas.
     *   4. Repetir intercambiando roles para el segundo hijo.
     *
     * OX garantiza que cada pieza aparece exactamente una vez → cromosoma válido.
     */
    private Pieza[][] cruzarOX(Pieza[] padre1, Pieza[] padre2) {
        int n = padre1.length; // int = 4 B
        contador.sumarAsignacion();

        // Elegir puntos de corte
        int p1 = rng.nextInt(n); // int = 4 B
        int p2 = rng.nextInt(n); // int = 4 B
        if (p1 > p2) { int t = p1; p1 = p2; p2 = t; }
        contador.sumarAsignaciones(2);

        Pieza[] hijo1 = oxHijo(padre1, padre2, p1, p2, n); // Pieza[] – ref
        Pieza[] hijo2 = oxHijo(padre2, padre1, p1, p2, n); // Pieza[] – ref
        contador.sumarAsignaciones(2);

        // ── Imprimir cruce ────────────────────────────────────────────────
        int aptP1 = calcularAptitud(padre1);
        int aptP2 = calcularAptitud(padre2);
        int aptH1 = calcularAptitud(hijo1);
        int aptH2 = calcularAptitud(hijo2);
        System.out.printf("    Padre1 %s  puntuación: %d%n", resumenCromosoma(padre1), aptP1);
        System.out.printf("    Padre2 %s  puntuación: %d%n", resumenCromosoma(padre2), aptP2);
        System.out.printf("    Hijo1  %s  puntuación: %d%n", resumenCromosoma(hijo1),  aptH1);
        System.out.printf("    Hijo2  %s  puntuación: %d%n", resumenCromosoma(hijo2),  aptH2);
        System.out.printf("    Segmento copiado: posiciones [%d..%d]%n", p1, p2);
        System.out.println("    ─────────────────────────────────────");

        return new Pieza[][]{hijo1, hijo2};
    }

    /**
     * Construye un hijo OX copiando el segmento [p1..p2] de main
     * y llenando el resto con piezas de other en orden (sin repetir).
     */
    private Pieza[] oxHijo(Pieza[] main, Pieza[] other, int p1, int p2, int n) {
        Pieza[] hijo = new Pieza[n]; // Pieza[] – ref

        // 1. Copiar segmento de main
        for (int i = p1; i <= p2; i++) {
            hijo[i] = main[i];
            contador.sumarAsignacion();
        }

        // 2. Recolectar piezas de other que NO están en el segmento copiado
        //    Recorremos other empezando desde (p2+1)%n para preservar el orden OX
        List<Pieza> restantes = new ArrayList<>(); // List – ref
        contador.sumarAsignacion();
        for (int k = 0; k < n; k++) {
            contador.sumarComparacion();
            int idx = (p2 + 1 + k) % n; // int = 4 B
            contador.sumarAsignacion();
            // Comparación por referencia (identidad de objeto) — cada pieza es única
            boolean enSegmento = false; // boolean = 1 B
            contador.sumarAsignacion();
            for (int s = p1; s <= p2; s++) {
                contador.sumarComparacion();
                if (other[idx] == hijo[s]) { // comparación de referencia
                    enSegmento = true;
                    contador.sumarAsignacion();
                    break;
                }
            }
            if (!enSegmento) {
                contador.sumarComparacion();
                restantes.add(other[idx]);
                contador.sumarAsignacion();
            }
        }

        // 3. Llenar posiciones fuera del segmento (en mismo orden circular)
        int ri = 0; // int = 4 B
        contador.sumarAsignacion();
        for (int k = 0; k < n; k++) {
            contador.sumarComparacion();
            int idx = (p2 + 1 + k) % n; // int = 4 B
            contador.sumarAsignacion();
            if (idx < p1 || idx > p2) { // posición fuera del segmento
                contador.sumarComparacion();
                hijo[idx] = restantes.get(ri++);
                contador.sumarAsignacion();
            }
        }
        return hijo;
    }

    // ── Mutación ──────────────────────────────────────────────────────────
    /**
     * Detecta hijos duplicados y aplica mutación (intercambio de dos genes).
     * La mutación solo se acepta si NO empeora la aptitud.
     */
    private void aplicarMutacion(List<Pieza[]> hijos) {
        List<String> vistas = new ArrayList<>(); // control de duplicados
        contador.sumarAsignacion();

        for (int h = 0; h < hijos.size(); h++) {
            contador.sumarComparacion();
            String clave = claveCromosoma(hijos.get(h)); // String – ref
            contador.sumarAsignacion();

            if (vistas.contains(clave)) {
                contador.sumarComparacion();
                // Individuo duplicado → aplicar mutación: intercambiar dos genes
                Pieza[] original = hijos.get(h); // Pieza[] – ref
                Pieza[] mutado   = original.clone(); // Pieza[] – ref
                contador.sumarAsignaciones(2);

                int m1 = rng.nextInt(mutado.length); // int = 4 B
                int m2 = rng.nextInt(mutado.length); // int = 4 B
                contador.sumarAsignaciones(2);

                Pieza tmp   = mutado[m1]; // Pieza – ref
                mutado[m1] = mutado[m2];
                mutado[m2] = tmp;
                contador.sumarAsignaciones(3);

                int aptOriginal = calcularAptitud(original); // int = 4 B
                int aptMutado   = calcularAptitud(mutado);   // int = 4 B
                contador.sumarAsignaciones(2);

                System.out.printf("  [Mutación] Individuo %s  →  puntuación: %d%n",
                        resumenCromosoma(original), aptOriginal);
                System.out.printf("             Mutado    %s  →  puntuación: %d%n",
                        resumenCromosoma(mutado), aptMutado);

                if (aptMutado >= aptOriginal) {
                    contador.sumarComparacion();
                    hijos.set(h, mutado);
                    contador.sumarAsignacion();
                    System.out.println("             ✓ Mutación ACEPTADA");
                    vistas.add(claveCromosoma(mutado));
                    contador.sumarAsignacion();
                } else {
                    System.out.println("             ✗ Mutación DESCARTADA");
                    vistas.add(clave);
                    contador.sumarAsignacion();
                }
            } else {
                vistas.add(clave);
                contador.sumarAsignacion();
            }
        }
    }

    // ── Utilidades ────────────────────────────────────────────────────────
    /** Convierte el cromosoma en un string clave para detectar duplicados. */
    private String claveCromosoma(Pieza[] c) {
        StringBuilder sb = new StringBuilder();
        for (Pieza p : c) sb.append(p.getNorte()).append(p.getEste())
                .append(p.getSur()).append(p.getOeste()).append('|');
        return sb.toString();
    }

    /** Resumen compacto del cromosoma para impresión en consola. */
    private String resumenCromosoma(Pieza[] c) {
        if (c.length <= 4) {
            StringBuilder sb = new StringBuilder("[");
            for (Pieza p : c)
                sb.append(p.getNorte()).append(p.getEste())
                        .append(p.getSur()).append(p.getOeste()).append(" ");
            return sb.append("]").toString();
        }
        // Para puzzles grandes: mostrar solo las primeras 3 piezas
        return String.format("[%s %s ... (%d piezas)]",
                c[0].toStringCorto(), c[1].toStringCorto(), c.length);
    }

    /** Construye un Rompecabezas a partir de un cromosoma. */
    private Rompecabezas construirRompecabezas(Pieza[] cromosoma) {
        Rompecabezas r = new Rompecabezas(tamano);
        for (int i = 0; i < tamano; i++)
            for (int j = 0; j < tamano; j++)
                r.colocarPieza(i, j, cromosoma[i * tamano + j]);
        return r;
    }

    // ── Impresión de resultados ────────────────────────────────────────────
    /**
     * Imprime la tabla de medición empírica del algoritmo genético.
     * @param variante  descripción de la variante ejecutada
     * @param resultado rompecabezas con la mejor solución encontrada
     */
    public void imprimirResultados(String variante, Rompecabezas resultado) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf ("║  ALGORITMO GENÉTICO — %dx%d — %s%n", tamano, tamano, variante);
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.printf ("║  Aptitud final:          %,35d ║%n", (long)(aptitudes.length > 0 ? aptitudes[0] : 0));
        System.out.printf ("║  Aptitud máxima posible: %,35d ║%n", (long)(2 * tamano * (tamano - 1)));
        System.out.printf ("║  Líneas de código fuente:%,35d ║%n", (long) LINEAS_CODIGO);
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        contador.imprimirResultados("Algoritmo Genético", tamano);
        System.out.println("\n  Mejor solución encontrada:");
        System.out.println(resultado.toString());
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public Contador getContador()  { return contador; }
    public int[]    getAptitudes() { return aptitudes; }
}
