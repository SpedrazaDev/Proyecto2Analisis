package modelo;

/**
 * Representa una pieza del rompecabezas con 4 valores numéricos en sentido
 * de las manecillas del reloj: norte (top), este (right), sur (bottom), oeste (left).
 *
 * Ejemplo de pieza {9,1,1,4}: norte=9, este=1, sur=1, oeste=4.
 *
 * Documentación interna
 * Fecha de inicio: 25/05/2026
 * Última modificación: 25/05/2026
 */
public class Pieza {

    // ── Constantes de dirección ────────────────────────────────────────────
    public static final int NORTE = 0;
    public static final int ESTE  = 1;
    public static final int SUR   = 2;
    public static final int OESTE = 3;

    // ── Atributos ──────────────────────────────────────────────────────────
    /** Valores en sentido horario: [norte, este, sur, oeste]. */
    private int[] valores;   // int[4] = 4 × 4 B = 16 B + overhead arreglo 12 B = 28 B
    /** Identificador original para rastrear la pieza en el puzzle solución. */
    private int idOriginal;  // int = 4 B

    // Memoria por pieza: 28 B (array int[4]) + 4 B (idOriginal) + 16 B (header objeto) = 48 B
    public static final long BYTES_POR_PIEZA = 48L;

    // ── Constructores ──────────────────────────────────────────────────────
    /**
     * Crea una pieza con sus cuatro valores de borde.
     * @param norte valor del borde superior
     * @param este  valor del borde derecho
     * @param sur   valor del borde inferior
     * @param oeste valor del borde izquierdo
     */
    public Pieza(int norte, int este, int sur, int oeste) {
        this.valores   = new int[]{norte, este, sur, oeste};
        this.idOriginal = -1;
    }

    /** Constructor que recibe un arreglo ya construido (copia defensiva). */
    public Pieza(int[] vals) {
        this.valores   = vals.clone();
        this.idOriginal = -1;
    }

    // ── Accesores de borde ─────────────────────────────────────────────────
    public int getNorte() { return valores[NORTE]; }
    public int getEste()  { return valores[ESTE];  }
    public int getSur()   { return valores[SUR];   }
    public int getOeste() { return valores[OESTE]; }
    public int getValor(int dir) { return valores[dir]; }

    // ── Rotación ──────────────────────────────────────────────────────────
    /**
     * Retorna una NUEVA pieza rotada 90° en sentido horario.
     * Rotación horaria: {n,e,s,o} → {o,n,e,s}
     * El borde que apuntaba al oeste ahora apunta al norte, etc.
     */
    public Pieza rotar90() {
        return new Pieza(valores[OESTE], valores[NORTE], valores[ESTE], valores[SUR]);
    }

    /**
     * Retorna un arreglo con las 4 rotaciones posibles de esta pieza.
     * rotaciones[0] = 0°, [1] = 90°, [2] = 180°, [3] = 270°.
     */
    public Pieza[] obtenerRotaciones() {
        Pieza[] rots = new Pieza[4];
        rots[0] = new Pieza(valores.clone());
        rots[1] = rots[0].rotar90();
        rots[2] = rots[1].rotar90();
        rots[3] = rots[2].rotar90();
        return rots;
    }

    // ── Identificador ─────────────────────────────────────────────────────
    public int  getIdOriginal()       { return idOriginal; }
    public void setIdOriginal(int id) { this.idOriginal = id; }

    // ── Comparación ───────────────────────────────────────────────────────
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Pieza)) return false;
        Pieza o = (Pieza) obj;
        for (int i = 0; i < 4; i++)
            if (this.valores[i] != o.valores[i]) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int v : valores) h = 31 * h + v;
        return h;
    }

    // ── Representación ────────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[N:%-2d E:%-2d S:%-2d O:%-2d]",
                valores[NORTE], valores[ESTE], valores[SUR], valores[OESTE]);
    }

    /** Representación compacta para logs de genético. */
    public String toStringCorto() {
        return String.format("%d%d%d%d",
                valores[NORTE], valores[ESTE], valores[SUR], valores[OESTE]);
    }
}
