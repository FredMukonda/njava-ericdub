package njava.ericdub.sci;

/** A rectangular array stored column by column, with optional further dimensions. */
public abstract class Arr extends Val {
    int r, c;
    /** All dimensions when there are more than two, otherwise null. */
    int[] nd;

    public final int rows() { return r; }
    public final int cols() { return c; }
    public final int size() { return r * c; }

    /** An array of the same kind with r x c default elements. */
    abstract Arr make(int r, int c);
    /** Copies element j of src (same kind) into element i. */
    abstract void put(int i, Arr src, int j);
    /** A copy with its own storage. */
    abstract Arr copy();

    int[] dims() { return nd != null ? nd : new int[]{r, c}; }
    Arr dims(int[] d) {
        int n = d.length;
        while (n > 2 && d[n - 1] == 1) n--;
        if (n > 2) {
            nd = java.util.Arrays.copyOf(d, n);
            r = d[0]; int k = 1; for (int i = 1; i < n; i++) k *= d[i]; c = k;
        } else { nd = null; r = d[0]; c = n > 1 ? d[1] : 1; }
        return this;
    }
    Arr reshape(int r, int c) {
        if ((long) r * c != size()) throw new SciError("matrix: the new size " + r + "x" + c + " does not hold " + size() + " elements.");
        Arr a = make(r, c);
        for (int i = 0; i < a.size(); i++) a.put(i, this, i);
        return a;
    }
    Arr t() {
        Arr a = make(c, r);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) a.put(j + i * c, this, i + j * r);
        return a;
    }
    /** The elements at the given zero-based positions, as an r x c array. */
    Arr take(int[] at, int r, int c) {
        Arr a = make(r, c);
        for (int i = 0; i < at.length; i++) a.put(i, this, at[i]);
        return a;
    }
    boolean vec() { return r == 1 || c == 1; }
}
