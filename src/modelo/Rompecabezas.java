package modelo;

/**
 * Representa el tablero NxN del rompecabezas.
 * Gestiona la colocación de piezas y verifica restricciones de borde.
 *
 * Dos piezas adyacentes deben cumplir:
 *   - Pieza izquierda .este == pieza derecha .oeste
 *   - Pieza superior .sur  == pieza inferior .norte
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class Rompecabezas {

    // ── Atributos ──────────────────────────────────────────────────────────
    private int     tamano;      // int = 4 B
    private Pieza[][] tablero;   // referencia arreglo 2D = 8 B + tamano×8 B (refs filas)

    // ── Constructor ────────────────────────────────────────────────────────
    /**
     * Crea un tablero NxN vacío.
     * @param tamano número de filas y columnas
     */
    public Rompecabezas(int tamano) {
        this.tamano  = tamano;
        this.tablero = new Pieza[tamano][tamano];
    }

    // ── Getters y manipulación ─────────────────────────────────────────────
    public int   getTamano()                    { return tamano; }
    public Pieza getPieza(int f, int c)         { return tablero[f][c]; }
    public void  colocarPieza(int f, int c, Pieza p) { tablero[f][c] = p; }

    /** Deja todas las celdas en null. */
    public void limpiar() {
        for (int i = 0; i < tamano; i++)
            for (int j = 0; j < tamano; j++)
                tablero[i][j] = null;
    }

    // ── Validación ────────────────────────────────────────────────────────
    /**
     * Verifica si la pieza puede colocarse en (fila,col) respetando
     * el borde con la pieza a la izquierda y la pieza arriba.
     */
    public boolean esColocacionValida(int fila, int col, Pieza pieza) {
        if (col > 0 && tablero[fila][col - 1] != null) {
            if (tablero[fila][col - 1].getEste() != pieza.getOeste())
                return false;
        }
        if (fila > 0 && tablero[fila - 1][col] != null) {
            if (tablero[fila - 1][col].getSur() != pieza.getNorte())
                return false;
        }
        return true;
    }

    // ── Aptitud ───────────────────────────────────────────────────────────
    /**
     * Cuenta cuántos bordes internos coinciden en el tablero actual.
     * Máximo posible = 2 × N × (N-1).
     */
    public int calcularAptitud() {
        int bordes = 0;
        for (int i = 0; i < tamano; i++) {
            for (int j = 0; j < tamano; j++) {
                if (tablero[i][j] == null) continue;
                if (j + 1 < tamano && tablero[i][j + 1] != null
                        && tablero[i][j].getEste() == tablero[i][j + 1].getOeste())
                    bordes++;
                if (i + 1 < tamano && tablero[i + 1][j] != null
                        && tablero[i][j].getSur() == tablero[i + 1][j].getNorte())
                    bordes++;
            }
        }
        return bordes;
    }

    /** Aptitud máxima posible para este tamaño. */
    public int maxAptitud() { return 2 * tamano * (tamano - 1); }

    /** Retorna true si todas las celdas están llenas y todos los bordes calzan. */
    public boolean esSolucionCompleta() {
        for (int i = 0; i < tamano; i++)
            for (int j = 0; j < tamano; j++)
                if (tablero[i][j] == null) return false;
        return calcularAptitud() == maxAptitud();
    }

    // ── Impresión ─────────────────────────────────────────────────────────
    /**
     * Imprime el tablero en formato visual.
     * Para puzzles grandes (n > 5) usa formato compacto.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (tamano <= 5) {
            // Formato visual con norte/este/sur/oeste
            for (int i = 0; i < tamano; i++) {
                // Línea norte
                sb.append("  ");
                for (int j = 0; j < tamano; j++) {
                    if (tablero[i][j] != null)
                        sb.append(String.format("    N:%-2d     ", tablero[i][j].getNorte()));
                    else
                        sb.append("    N:??     ");
                }
                sb.append("\n  ");
                // Línea oeste-este
                for (int j = 0; j < tamano; j++) {
                    if (tablero[i][j] != null)
                        sb.append(String.format("O:%-2d  E:%-2d  ",
                                tablero[i][j].getOeste(), tablero[i][j].getEste()));
                    else
                        sb.append("O:??  E:??  ");
                }
                sb.append("\n  ");
                // Línea sur
                for (int j = 0; j < tamano; j++) {
                    if (tablero[i][j] != null)
                        sb.append(String.format("    S:%-2d     ", tablero[i][j].getSur()));
                    else
                        sb.append("    S:??     ");
                }
                sb.append("\n  ").append("─".repeat(13 * tamano)).append("\n");
            }
        } else {
            // Formato compacto para puzzles grandes
            for (int i = 0; i < tamano; i++) {
                sb.append("  ");
                for (int j = 0; j < tamano; j++) {
                    if (tablero[i][j] != null)
                        sb.append(tablero[i][j].toString()).append(" ");
                    else
                        sb.append("[N:?? E:?? S:?? O:??] ");
                }
                sb.append("\n");
            }
        }
        sb.append(String.format("  Aptitud: %d / %d\n", calcularAptitud(), maxAptitud()));
        return sb.toString();
    }

    // ── Memoria ───────────────────────────────────────────────────────────
    /**
     * Calcula la memoria en bytes del tablero (sin contar los objetos Pieza,
     * que se contabilizan en el algoritmo que los crea).
     */
    public long calcularMemoriaTablero() {
        // Referencia al arreglo bidimensional: 8 B
        // Arreglo de referencias de filas: 12 B header + tamano × 8 B
        // Cada fila (arreglo de Pieza): 12 B header + tamano × 8 B (referencias)
        long mem = 8;                                    // referencia tablero
        mem += 12 + (long) tamano * 8;                  // arreglo de filas
        mem += (long) tamano * (12 + (long) tamano * 8); // cada fila
        mem += 4;                                        // int tamano
        return mem;
    }
}
